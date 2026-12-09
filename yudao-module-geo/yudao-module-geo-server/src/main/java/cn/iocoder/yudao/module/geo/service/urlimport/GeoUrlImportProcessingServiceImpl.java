package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobLogDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobLogMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
import cn.iocoder.yudao.module.geo.service.urlimport.algorithm.GeoUrlImportAlgorithmClient;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

/**
 * URL 智能采集编排。解析步骤走 {@link GeoUrlImportAlgorithmClient}（现行 Mock）。
 */
@Service
@Slf4j
public class GeoUrlImportProcessingServiceImpl implements GeoUrlImportProcessingService {

    /** 模拟步骤间隔（每步 5 分钟，便于演示进度与详情态） */
    private static final long MOCK_STEP_SLEEP_MS = 5L * 60L * 1000L;

    @Resource private GeoUrlImportJobMapper jobMapper;
    @Resource private GeoUrlImportJobLogMapper jobLogMapper;
    @Resource private GeoUrlImportAlgorithmClient algorithmClient;
    @Resource private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource private GeoKeywordMapper keywordMapper;
    @Resource private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource private GeoTitleMapper titleMapper;

    @Override
    public boolean hasReadyAnalysisModel() {
        // 算法未接线前 Mock 始终可用；真实算法就绪后改为探测算法健康/密钥
        return true;
    }

    @Override
    public void assertAnalysisModelReady() {
        if (!hasReadyAnalysisModel()) {
            throw exception(AI_MODEL_NOT_READY);
        }
    }

    @Override
    public Map<String, String> normalizeInputUrl(String url) {
        String raw = StrUtil.trim(url);
        if (StrUtil.isBlank(raw)) {
            return Map.of("url", "", "host", "");
        }
        if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            raw = "https://" + raw;
        }
        try {
            URI uri = URI.create(raw);
            String host = uri.getHost();
            if (StrUtil.isBlank(host)) {
                throw exception(URL_IMPORT_INVALID_URL);
            }
            assertNotPrivateHost(host);
            String normalized = uri.getScheme() + "://" + host
                    + (uri.getPort() > 0 ? ":" + uri.getPort() : "")
                    + StrUtil.blankToDefault(uri.getRawPath(), "/")
                    + (uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "");
            return Map.of("url", normalized, "host", host);
        } catch (Exception ex) {
            if (ex.getClass().getName().contains("ServiceException")) {
                throw (RuntimeException) ex;
            }
            throw exception(URL_IMPORT_INVALID_URL);
        }
    }

    private void assertNotPrivateHost(String host) {
        try {
            InetAddress address = InetAddress.getByName(host);
            if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress() || address.isMulticastAddress()) {
                throw exception(URL_IMPORT_INVALID_URL);
            }
        } catch (Exception ex) {
            if (ex.getClass().getName().contains("ServiceException")) {
                throw (RuntimeException) ex;
            }
            // DNS 失败仍允许 host 字符串；后续算法/抓取可失败
        }
    }

    @Override
    public int processQueuedJobs(int limit) {
        List<GeoUrlImportJobDO> jobs = jobMapper.selectQueued(limit);
        for (GeoUrlImportJobDO job : jobs) {
            try {
                process(job);
            } catch (Exception ex) {
                log.warn("[processQueuedJobs] job={} failed: {}", job.getId(), ex.getMessage());
            }
        }
        return jobs.size();
    }

    @Override
    public void process(GeoUrlImportJobDO job) {
        if (job == null || isDemoFrozen(job)) {
            return;
        }
        // 乐观抢占 queued，避免 create 异步线程与 Scheduler / run 双跑
        LocalDateTime startedAt = job.getStartedAt() != null ? job.getStartedAt() : LocalDateTime.now();
        int claimed = jobMapper.update(null, new LambdaUpdateWrapper<GeoUrlImportJobDO>()
                .eq(GeoUrlImportJobDO::getId, job.getId())
                .eq(GeoUrlImportJobDO::getStatus, "queued")
                .set(GeoUrlImportJobDO::getStatus, "running")
                .set(GeoUrlImportJobDO::getProgressPercent, 1)
                .set(GeoUrlImportJobDO::getStartedAt, startedAt)
                .set(GeoUrlImportJobDO::getFinishedAt, null)
                .set(GeoUrlImportJobDO::getErrorMessage, ""));
        if (claimed == 0) {
            return;
        }
        job.setStatus("running");
        job.setProgressPercent(1);
        job.setStartedAt(startedAt);
        job.setFinishedAt(null);
        job.setErrorMessage("");

        List<String> outputs = parseOutputs(job);
        try {
            String sourceText;
            String sourceHtml;
            if ("pasted".equalsIgnoreCase(job.getSourceMode())) {
                sourceText = StrUtil.nullToEmpty(job.getPastedContent());
                sourceHtml = sourceText;
                sleepBriefly();
                advance(job, "fetch", 15, "geoUrlImport.log.readPasted");
            } else {
                sleepBriefly();
                advance(job, "fetch", 10, "geoUrlImport.log.fetchStart");
                sourceText = "Mock fetched content for " + StrUtil.blankToDefault(job.getNormalizedUrl(), job.getUrl());
                sourceHtml = "<p>" + sourceText + "</p>";
                sleepBriefly();
                advance(job, "fetch", 20, "geoUrlImport.log.fetchDone");
            }

            sleepBriefly();
            advance(job, "page_json", 30, "geoUrlImport.log.buildPageJson");
            String pageTitle = StrUtil.blankToDefault(job.getProjectName(),
                    StrUtil.blankToDefault(job.getSourceDomain(), "Mock page"));
            JSONObject pageJson = buildPageJson(job, pageTitle, sourceText);
            JSONObject page = new JSONObject();
            page.set("title", pageTitle);
            page.set("summary", StrUtil.maxLength(sourceText, 500));
            page.set("source_html", StrUtil.maxLength(sourceHtml, 20000));
            page.set("raw_json", pageJson);

            sleepBriefly();
            advance(job, "knowledge", 45, "geoUrlImport.log.generateKnowledge");
            if (outputs.contains("keywords")) {
                sleepBriefly();
                advance(job, "keywords", 65, "geoUrlImport.log.extractKeywords");
            }
            if (outputs.contains("titles")) {
                sleepBriefly();
                advance(job, "titles", 80, "geoUrlImport.log.generateTitles");
            }

            // 算法缺口：现行 Mock；接线后只换 GeoUrlImportAlgorithmClient 实现
            JSONObject analysis = algorithmClient.analyze(new GeoUrlImportAlgorithmClient.AnalyzeRequest(
                    job.getId(),
                    job.getSourceMode(),
                    job.getNormalizedUrl(),
                    job.getSourceDomain(),
                    job.getProjectName(),
                    job.getSourceLabel(),
                    sourceText,
                    outputs));
            analysis.set("page_json", pageJson);

            sleepBriefly();
            advance(job, "preview", 95, "geoUrlImport.log.preparePreview");

            JSONObject result = new JSONObject();
            result.set("page", page);
            result.set("analysis", analysis);
            result.set("source", new JSONObject()
                    .set("normalized_url", job.getNormalizedUrl())
                    .set("domain", job.getSourceDomain()));
            result.set("import", new JSONObject().set("status", "preview"));

            job.setResultJson(result.toString());
            job.setStatus("completed");
            job.setCurrentStep("preview");
            job.setProgressPercent(100);
            job.setFinishedAt(LocalDateTime.now());
            job.setErrorMessage("");
            jobMapper.updateById(job);
            appendLog(job.getId(), "preview", "info", "geoUrlImport.log.previewReady");
        } catch (Exception ex) {
            log.warn("[process] job={} error", job.getId(), ex);
            job.setStatus("failed");
            job.setErrorMessage(StrUtil.maxLength(ex.getMessage(), 1000));
            job.setFinishedAt(LocalDateTime.now());
            job.setProgressPercent(Math.max(1, job.getProgressPercent() == null ? 1 : job.getProgressPercent()));
            jobMapper.updateById(job);
            appendLog(job.getId(), job.getCurrentStep(), "error", "geoUrlImport.log.failed");
        }
    }

    private static JSONObject buildPageJson(GeoUrlImportJobDO job, String title, String sourceText) {
        JSONObject pageJson = new JSONObject();
        pageJson.set("url", StrUtil.blankToDefault(job.getNormalizedUrl(), job.getUrl()));
        pageJson.set("domain", StrUtil.nullToEmpty(job.getSourceDomain()));
        pageJson.set("title", title);
        pageJson.set("source_mode", job.getSourceMode());
        pageJson.set("chars", StrUtil.length(sourceText));
        pageJson.set("mock", true);
        JSONArray headings = new JSONArray();
        headings.add("Overview");
        headings.add("Key facts");
        headings.add("GEO notes");
        pageJson.set("headings", headings);
        pageJson.set("language", "en");
        pageJson.set("extracted_at", LocalDateTime.now().toString());
        return pageJson;
    }

    /** 演示冻结任务不推进（options_json.demo_frozen=true） */
    public static boolean isDemoFrozen(GeoUrlImportJobDO job) {
        if (job == null || StrUtil.isBlank(job.getOptionsJson())) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(JSONUtil.parseObj(job.getOptionsJson()).getBool("demo_frozen"));
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> commit(GeoUrlImportJobDO job) {
        if (StrUtil.isBlank(job.getResultJson())) {
            throw exception(URL_IMPORT_NOT_READY);
        }
        JSONObject result = JSONUtil.parseObj(job.getResultJson());
        JSONObject analysis = result.getJSONObject("analysis");
        if (analysis == null) {
            throw exception(URL_IMPORT_NOT_READY);
        }
        JSONObject importMeta = result.getJSONObject("import");
        if (importMeta != null && "imported".equals(importMeta.getStr("status"))) {
            return Map.of(
                    "knowledge_base", analysis.getStr("library_name") + " 知识库",
                    "keywords", 0,
                    "titles", 0);
        }

        List<String> outputs = parseOutputs(job);
        String libraryName = StrUtil.blankToDefault(analysis.getStr("library_name"),
                StrUtil.blankToDefault(job.getProjectName(), "Imported"));

        String knowledgeName = libraryName + " 知识库";
        String keywordName = libraryName + " 关键词库";
        String titleName = libraryName + " 标题库";
        int keywordCount = 0;
        int titleCount = 0;
        Long keywordLibraryId = null;

        try {
            if (outputs.contains("knowledge") && StrUtil.isNotBlank(analysis.getStr("knowledge_markdown"))) {
                GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
                kb.setName(knowledgeName);
                kb.setDescription(StrUtil.nullToEmpty(analysis.getStr("summary")));
                kb.setContent(analysis.getStr("knowledge_markdown"));
                kb.setSourceName(libraryName);
                kb.setSourceUrl(job.getNormalizedUrl());
                kb.setSourceType("url_import");
                kb.setReviewStatus("draft");
                kb.setRiskLevel("low");
                kb.setCharacterCount(kb.getContent() != null ? kb.getContent().length() : 0);
                kb.setWordCount(0);
                kb.setChunkCount(0);
                kb.setVectorizedChunkCount(0);
                knowledgeBaseMapper.insert(kb);
            }

            if (outputs.contains("keywords")) {
                GeoKeywordLibraryDO lib = new GeoKeywordLibraryDO();
                lib.setName(keywordName);
                lib.setDescription("Imported from URL import #" + job.getId());
                lib.setKeywordCount(0);
                keywordLibraryMapper.insert(lib);
                keywordLibraryId = lib.getId();
                JSONArray keywords = analysis.getJSONArray("keywords");
                if (keywords != null) {
                    for (Object item : keywords) {
                        String name = String.valueOf(item).trim();
                        if (name.isEmpty()) {
                            continue;
                        }
                        GeoKeywordDO kw = new GeoKeywordDO();
                        kw.setLibraryId(lib.getId());
                        kw.setName(name);
                        keywordMapper.insert(kw);
                        keywordCount++;
                    }
                }
                lib.setKeywordCount(keywordCount);
                keywordLibraryMapper.updateById(lib);
            }

            if (outputs.contains("titles")) {
                GeoTitleLibraryDO lib = new GeoTitleLibraryDO();
                lib.setName(titleName);
                lib.setDescription("Imported from URL import #" + job.getId());
                lib.setTitleCount(0);
                lib.setKeywordLibraryId(keywordLibraryId);
                lib.setIsAiGenerated(true);
                titleLibraryMapper.insert(lib);
                JSONArray titles = analysis.getJSONArray("titles");
                if (titles != null) {
                    for (Object item : titles) {
                        String title = String.valueOf(item).trim();
                        if (title.isEmpty()) {
                            continue;
                        }
                        GeoTitleDO row = new GeoTitleDO();
                        row.setLibraryId(lib.getId());
                        row.setTitle(title);
                        row.setIsAiGenerated(true);
                        titleMapper.insert(row);
                        titleCount++;
                    }
                }
                lib.setTitleCount(titleCount);
                titleLibraryMapper.updateById(lib);
            }
        } catch (Exception ex) {
            throw exception(URL_IMPORT_COMMIT_FAILED);
        }

        importMeta = importMeta == null ? new JSONObject() : importMeta;
        importMeta.set("status", "imported");
        result.set("import", importMeta);
        job.setResultJson(result.toString());
        job.setCurrentStep("imported");
        jobMapper.updateById(job);
        appendLog(job.getId(), "imported", "info", "geoUrlImport.log.commitDone");

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("knowledge_base", knowledgeName);
        summary.put("keywords", keywordCount);
        summary.put("titles", titleCount);
        return summary;
    }

    private List<String> parseOutputs(GeoUrlImportJobDO job) {
        if (StrUtil.isNotBlank(job.getOutputsJson())) {
            try {
                return JSONUtil.parseArray(job.getOutputsJson()).toList(String.class);
            } catch (Exception ignored) {
            }
        }
        JSONObject options = parseOptions(job);
        if (options.getJSONArray("outputs") != null) {
            return options.getJSONArray("outputs").toList(String.class);
        }
        return List.of("knowledge", "keywords", "titles");
    }

    private JSONObject parseOptions(GeoUrlImportJobDO job) {
        if (StrUtil.isBlank(job.getOptionsJson())) {
            return new JSONObject();
        }
        try {
            return JSONUtil.parseObj(job.getOptionsJson());
        } catch (Exception ex) {
            return new JSONObject();
        }
    }

    private void advance(GeoUrlImportJobDO job, String step, int progress, String message) {
        job.setCurrentStep(step);
        job.setProgressPercent(progress);
        jobMapper.updateById(job);
        appendLog(job.getId(), step, "info", message);
    }

    private void appendLog(Long jobId, String step, String level, String message) {
        GeoUrlImportJobLogDO logRow = new GeoUrlImportJobLogDO();
        logRow.setJobId(jobId);
        logRow.setStep(step);
        logRow.setLevel(level);
        logRow.setMessage(StrUtil.maxLength(message, 2000));
        jobLogMapper.insert(logRow);
    }

    private static void sleepBriefly() {
        try {
            Thread.sleep(MOCK_STEP_SLEEP_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

}
