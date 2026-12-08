package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobLogDO;
import cn.iocoder.yudao.module.geo.dal.mysql.aimodel.GeoAiModelMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobLogMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
import cn.iocoder.yudao.module.geo.service.llm.GeoLlmClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

@Service
@Slf4j
public class GeoUrlImportProcessingServiceImpl implements GeoUrlImportProcessingService {

    private static final Pattern JSON_BLOCK = Pattern.compile("\\{[\\s\\S]*}|\\[[\\s\\S]*]");

    @Resource private GeoAiModelMapper aiModelMapper;
    @Resource private GeoUrlImportJobMapper jobMapper;
    @Resource private GeoUrlImportJobLogMapper jobLogMapper;
    @Resource private GeoLlmClient llmClient;
    @Resource private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource private GeoKeywordMapper keywordMapper;
    @Resource private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource private GeoTitleMapper titleMapper;

    @Override
    public boolean hasReadyAnalysisModel() {
        return !listReadyChatModels().isEmpty();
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
        } catch (ServiceExceptionLike ignored) {
            throw exception(URL_IMPORT_INVALID_URL);
        } catch (Exception ex) {
            throw exception(URL_IMPORT_INVALID_URL);
        }
    }

    /** marker for private catch above */
    private static class ServiceExceptionLike extends RuntimeException {}

    private void assertNotPrivateHost(String host) {
        try {
            InetAddress address = InetAddress.getByName(host);
            if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress() || address.isMulticastAddress()) {
                throw exception(URL_IMPORT_INVALID_URL);
            }
        } catch (Exception ex) {
            // DNS failure: still allow host string; fetch step may fail
            if (ex.getClass().getName().contains("ServiceException")) {
                throw (RuntimeException) ex;
            }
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
        assertAnalysisModelReady();
        job.setStatus("running");
        job.setStartedAt(job.getStartedAt() != null ? job.getStartedAt() : LocalDateTime.now());
        job.setFinishedAt(null);
        job.setErrorMessage("");
        jobMapper.updateById(job);

        JSONObject options = parseOptions(job);
        List<String> outputs = options.getJSONArray("outputs") != null
                ? options.getJSONArray("outputs").toList(String.class)
                : List.of("knowledge", "keywords", "titles");

        try {
            String sourceText = "";
            String sourceHtml = "";
            if ("pasted".equalsIgnoreCase(job.getSourceMode())) {
                sourceText = StrUtil.nullToEmpty(job.getPastedContent());
                sourceHtml = sourceText;
                advance(job, "fetch", 15, "Read pasted content");
            } else {
                advance(job, "fetch", 10, "Fetching URL");
                sourceHtml = fetchUrl(job.getNormalizedUrl());
                sourceText = stripHtml(sourceHtml);
                advance(job, "fetch", 20, "Fetched source page");
            }

            advance(job, "page_json", 30, "Building page JSON");
            JSONObject page = new JSONObject();
            page.set("summary", StrUtil.maxLength(sourceText, 500));
            page.set("source_html", StrUtil.maxLength(sourceHtml, 20000));
            page.set("raw_json", new JSONObject().set("url", job.getNormalizedUrl()).set("chars", sourceText.length()));

            GeoAiModelDO model = listReadyChatModels().get(0);
            JSONObject analysis = new JSONObject();
            analysis.set("analysis_source", "ai");
            analysis.set("model", new JSONObject().set("name", model.getName()).set("model_id", model.getModelId()));

            // 1) clean
            advance(job, "knowledge", 40, "Cleaning page with AI");
            String cleanRaw = chatWithFailover(List.of(
                    "You extract structured business facts from a web page. Reply with JSON only: "
                            + "{\"clean_title\":\"\",\"summary\":\"\",\"text\":\"\",\"core_business\":{},\"entities\":[],\"facts\":[],\"noise_removed\":[]}",
                    "URL: " + job.getNormalizedUrl() + "\nCONTENT:\n" + StrUtil.maxLength(sourceText, 12000)));
            JSONObject clean = parseJsonObject(cleanRaw);
            String cleanedText = StrUtil.blankToDefault(clean.getStr("text"), sourceText);
            String cleanTitle = StrUtil.blankToDefault(clean.getStr("clean_title"),
                    StrUtil.blankToDefault(job.getProjectName(), "Imported page"));

            if (outputs.contains("knowledge")) {
                advance(job, "knowledge", 55, "Generating knowledge markdown");
                String knowledgeRaw = chatWithFailover(List.of(
                        "Create a knowledge base article from cleaned facts. Reply JSON only: "
                                + "{\"summary\":\"\",\"library_name\":\"\",\"knowledge_markdown\":\"# ...\"}",
                        "Title: " + cleanTitle + "\nSummary: " + clean.getStr("summary") + "\nText:\n"
                                + StrUtil.maxLength(cleanedText, 10000)));
                JSONObject knowledge = parseJsonObject(knowledgeRaw);
                analysis.set("summary", knowledge.getStr("summary"));
                analysis.set("library_name", StrUtil.blankToDefault(knowledge.getStr("library_name"), cleanTitle));
                analysis.set("knowledge_markdown", knowledge.getStr("knowledge_markdown"));
            } else {
                analysis.set("library_name", cleanTitle);
                analysis.set("summary", clean.getStr("summary"));
                analysis.set("knowledge_markdown", "");
            }

            if (outputs.contains("keywords")) {
                advance(job, "keywords", 70, "Extracting GEO keywords");
                String keywordsRaw = chatWithFailover(List.of(
                        "Extract about 10 core business keywords for GEO. Reply JSON only: {\"keywords\":[\"...\"]}",
                        StrUtil.maxLength(cleanedText, 8000)));
                analysis.set("keywords", extractStringList(keywordsRaw, "keywords"));
            } else {
                analysis.set("keywords", new JSONArray());
            }

            if (outputs.contains("titles")) {
                advance(job, "titles", 85, "Generating title candidates");
                String titlesRaw = chatWithFailover(List.of(
                        "Generate about 20 GEO-oriented title candidates. Reply JSON only: {\"titles\":[\"...\"]}",
                        "Library: " + analysis.getStr("library_name") + "\nKeywords: " + analysis.get("keywords")
                                + "\nSummary: " + analysis.getStr("summary")));
                analysis.set("titles", extractStringList(titlesRaw, "titles"));
            } else {
                analysis.set("titles", new JSONArray());
            }

            analysis.set("page_json", page.get("raw_json"));

            JSONObject result = new JSONObject();
            result.set("page", page);
            result.set("analysis", analysis);
            result.set("import", new JSONObject().set("status", "preview"));

            job.setResultJson(result.toString());
            job.setStatus("completed");
            job.setCurrentStep("preview");
            job.setProgressPercent(100);
            job.setFinishedAt(LocalDateTime.now());
            job.setErrorMessage("");
            jobMapper.updateById(job);
            appendLog(job.getId(), "preview", "info", "Preview ready");
        } catch (Exception ex) {
            log.warn("[process] job={} error", job.getId(), ex);
            job.setStatus("failed");
            job.setErrorMessage(StrUtil.maxLength(ex.getMessage(), 1000));
            job.setFinishedAt(LocalDateTime.now());
            job.setProgressPercent(Math.max(1, job.getProgressPercent() == null ? 1 : job.getProgressPercent()));
            jobMapper.updateById(job);
            appendLog(job.getId(), job.getCurrentStep(), "error", "Failed: " + ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> commit(GeoUrlImportJobDO job) {
        if (!"completed".equals(job.getStatus()) && !"preview".equals(job.getCurrentStep())) {
            // allow completed preview
        }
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
        appendLog(job.getId(), "imported", "info", "Committed into material libraries");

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

    private List<GeoAiModelDO> listReadyChatModels() {
        return aiModelMapper.selectList(new LambdaQueryWrapperX<GeoAiModelDO>()
                .eq(GeoAiModelDO::getStatus, "active")
                .eq(GeoAiModelDO::getModelType, "chat")
                .ne(GeoAiModelDO::getApiUrl, "")
                .ne(GeoAiModelDO::getApiKey, "")
                .orderByAsc(GeoAiModelDO::getFailoverPriority)
                .orderByAsc(GeoAiModelDO::getId));
    }

    private String chatWithFailover(List<String> prompts) {
        List<GeoAiModelDO> models = listReadyChatModels();
        Exception last = null;
        for (GeoAiModelDO model : models) {
            try {
                if (prompts.size() >= 2) {
                    return llmClient.chat(model, prompts.get(0), prompts.get(1));
                }
                return llmClient.chat(model, prompts.get(0));
            } catch (Exception ex) {
                last = ex;
                log.warn("[chatWithFailover] model={} failed: {}", model.getId(), ex.getMessage());
            }
        }
        throw new IllegalStateException(last != null ? last.getMessage() : "No AI model available");
    }

    private String fetchUrl(String url) {
        try (HttpResponse response = HttpRequest.get(url)
                .timeout(30_000)
                .header("User-Agent", "OverallGeoUrlImport/1.0")
                .execute()) {
            if (!response.isOk()) {
                throw new IllegalStateException("Fetch HTTP " + response.getStatus());
            }
            return response.body();
        }
    }

    private static String stripHtml(String html) {
        if (html == null) {
            return "";
        }
        String text = html.replaceAll("(?is)<script[^>]*>.*?</script>", " ")
                .replaceAll("(?is)<style[^>]*>.*?</style>", " ")
                .replaceAll("(?is)<[^>]+>", " ")
                .replaceAll("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return text;
    }

    private static JSONObject parseJsonObject(String raw) {
        String body = StrUtil.nullToEmpty(raw).trim();
        try {
            if (body.startsWith("{")) {
                return JSONUtil.parseObj(body);
            }
            Matcher matcher = JSON_BLOCK.matcher(body);
            if (matcher.find()) {
                String block = matcher.group();
                if (block.startsWith("{")) {
                    return JSONUtil.parseObj(block);
                }
            }
        } catch (Exception ignored) {
        }
        JSONObject fallback = new JSONObject();
        fallback.set("summary", StrUtil.maxLength(body, 300));
        fallback.set("text", body);
        fallback.set("library_name", "Imported");
        fallback.set("knowledge_markdown", "# Imported\n\n" + StrUtil.maxLength(body, 2000));
        return fallback;
    }

    private static JSONArray extractStringList(String raw, String key) {
        try {
            JSONObject obj = parseJsonObject(raw);
            if (obj.getJSONArray(key) != null) {
                return obj.getJSONArray(key);
            }
        } catch (Exception ignored) {
        }
        JSONArray arr = new JSONArray();
        for (String line : StrUtil.nullToEmpty(raw).split("\\n")) {
            String item = line.replaceAll("^\\s*\\d+[.)]\\s*", "").trim();
            if (item.length() > 1) {
                arr.add(item);
            }
        }
        return arr;
    }

}
