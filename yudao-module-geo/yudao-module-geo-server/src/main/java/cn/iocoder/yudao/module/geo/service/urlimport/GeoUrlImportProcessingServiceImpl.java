package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportCommitReqVO;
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
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import cn.iocoder.yudao.module.geo.service.urlimport.algorithm.GeoUrlImportAlgorithmClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.net.InetAddress;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

/**
 * URL 智能采集编排。对接外部算法服务 {@link GeoUrlImportAlgorithmClient}（fz-content `/api/v1/url-import`）。
 */
@Service
@Slf4j
public class GeoUrlImportProcessingServiceImpl implements GeoUrlImportProcessingService {

    private static final ZoneId SYSTEM_ZONE = ZoneId.of("Asia/Shanghai");
    private static final String OPT_ALGO_JOB_ID = "algorithm_job_id";
    private static final String OPT_ALGO_LAST_LOG_ID = "algorithm_last_log_id";
    private static final String OPT_CONTENT_LANGUAGE = "content_language";

    private final ConcurrentHashMap<Long, Object> syncLocks = new ConcurrentHashMap<>();

    @Resource private GeoUrlImportJobMapper jobMapper;
    @Resource private GeoUrlImportJobLogMapper jobLogMapper;
    @Resource private GeoUrlImportAlgorithmClient algorithmClient;
    @Resource private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource private GeoKnowledgeBaseService knowledgeBaseService;
    @Resource private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource private GeoKeywordMapper keywordMapper;
    @Resource private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource private GeoTitleMapper titleMapper;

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
            // DNS 失败仍允许 host 字符串；算法侧还会做 SSRF 与抓取校验
        }
    }

    @Override
    public Long createAndSubmit(GeoUrlImportJobSaveReqVO createReqVO) {
        String sourceMode = StrUtil.blankToDefault(createReqVO.getSourceMode(), "url");
        Map<String, String> normalized = Map.of("url", "", "host", "");
        if (!"pasted".equalsIgnoreCase(sourceMode)) {
            if (StrUtil.isBlank(createReqVO.getUrl())) {
                throw exception(URL_IMPORT_INVALID_URL);
            }
            normalized = normalizeInputUrl(createReqVO.getUrl());
        } else {
            if (StrUtil.isBlank(createReqVO.getPastedContent())) {
                throw exception(URL_IMPORT_PASTED_CONTENT_REQUIRED);
            }
            if (StrUtil.isNotBlank(createReqVO.getUrl())) {
                try {
                    normalized = normalizeInputUrl(createReqVO.getUrl());
                } catch (Exception ignored) {
                    normalized = Map.of("url", StrUtil.nullToEmpty(createReqVO.getUrl()), "host", "");
                }
            }
        }

        List<String> outputs = createReqVO.getOutputs() == null || createReqVO.getOutputs().isEmpty()
                ? List.of("knowledge", "keywords", "titles")
                : createReqVO.getOutputs();
        String contentLanguage = resolveContentLanguage(createReqVO.getLanguage());
        GeoUrlImportAlgorithmClient.AlgorithmContext ctx = buildCurrentContext(contentLanguage);

        // 先向算法服务创建异步任务，失败时不落脏记录
        JsonNode algoResp = algorithmClient.createJob(new GeoUrlImportAlgorithmClient.CreateJobRequest(
                sourceMode,
                StrUtil.blankToDefault(normalized.get("url"), createReqVO.getUrl()),
                createReqVO.getPastedContent(),
                createReqVO.getProjectName(),
                createReqVO.getSourceLabel(),
                createReqVO.getNotes(),
                outputs,
                contentLanguage,
                true
        ), ctx);

        Long algoJobId = getLong(algoResp, "id");
        GeoUrlImportJobDO job = new GeoUrlImportJobDO();
        job.setSourceMode(sourceMode);
        job.setUrl(StrUtil.nullToEmpty(createReqVO.getUrl()));
        job.setNormalizedUrl(StrUtil.blankToDefault(getText(algoResp, "normalized_url"), normalized.getOrDefault("url", "")));
        job.setSourceDomain(StrUtil.blankToDefault(getText(algoResp, "source_domain"), normalized.getOrDefault("host", "")));
        job.setPastedContent(createReqVO.getPastedContent());
        job.setProjectName(StrUtil.maxLength(StrUtil.blankToDefault(
                createReqVO.getProjectName(), getText(algoResp, "page_title")), 128));
        job.setSourceLabel(StrUtil.nullToEmpty(createReqVO.getSourceLabel()));
        job.setNotes(StrUtil.nullToEmpty(createReqVO.getNotes()));
        job.setOutputsJson(JSONUtil.toJsonStr(outputs));
        job.setStatus(StrUtil.blankToDefault(getText(algoResp, "status"), "queued"));
        job.setCurrentStep(StrUtil.blankToDefault(getText(algoResp, "current_step"), "queued"));
        job.setProgressPercent(getInt(algoResp, "progress_percent", 0));

        Map<String, Object> options = new HashMap<>();
        options.put("project_name", job.getProjectName());
        options.put("source_mode", sourceMode);
        options.put("source_label", job.getSourceLabel());
        options.put("notes", job.getNotes());
        options.put("outputs", outputs);
        options.put(OPT_CONTENT_LANGUAGE, contentLanguage);
        if (algoJobId != null) {
            options.put(OPT_ALGO_JOB_ID, algoJobId);
            options.put(OPT_ALGO_LAST_LOG_ID, 0L);
        }
        job.setOptionsJson(JSONUtil.toJsonStr(options));
        job.setResultJson("");
        job.setErrorMessage(StrUtil.nullToEmpty(getText(algoResp, "error_message")));
        job.setStartedAt(parseAlgoDateTime(getText(algoResp, "started_at")));
        job.setFinishedAt(parseAlgoDateTime(getText(algoResp, "finished_at")));
        jobMapper.insert(job);

        appendLog(job.getId(), "queued", "info", "geoUrlImport.log.jobCreated", LocalDateTime.now());
        return job.getId();
    }

    @Override
    public GeoUrlImportJobDO syncFromAlgorithm(GeoUrlImportJobDO job) {
        if (job == null || isDemoFrozen(job)) {
            return job;
        }
        Object lock = syncLocks.computeIfAbsent(job.getId(), k -> new Object());
        synchronized (lock) {
            GeoUrlImportJobDO latest = jobMapper.selectById(job.getId());
            if (latest == null || isDemoFrozen(latest)) {
                return latest;
            }
            JSONObject options = parseOptions(latest);
            Long algoJobId = options.getLong(OPT_ALGO_JOB_ID);
            if (algoJobId == null) {
                return latest;
            }
            GeoUrlImportAlgorithmClient.AlgorithmContext ctx = buildContextForJob(latest, options);
            try {
                JsonNode statusNode = algorithmClient.getJobStatus(algoJobId, ctx);
                if (statusNode == null || statusNode.isNull()) {
                    return latest;
                }
                String newStatus = StrUtil.blankToDefault(getText(statusNode, "status"), latest.getStatus());
                String newStep = StrUtil.blankToDefault(getText(statusNode, "current_step"), latest.getCurrentStep());
                int newProgress = getInt(statusNode, "progress_percent",
                        latest.getProgressPercent() == null ? 0 : latest.getProgressPercent());
                String newError = StrUtil.nullToEmpty(getText(statusNode, "error_message"));
                LocalDateTime newFinishedAt = parseAlgoDateTime(getText(statusNode, "finished_at"));
                boolean resultReady = getBool(statusNode, "result_ready") || "completed".equals(newStatus);

                // 增量同步算法日志
                long lastLogId = options.getLong(OPT_ALGO_LAST_LOG_ID, 0L);
                long maxLogId = syncLogs(latest.getId(), statusNode.get("logs"), lastLogId);
                boolean optionsChanged = false;
                if (maxLogId > lastLogId) {
                    options.set(OPT_ALGO_LAST_LOG_ID, maxLogId);
                    optionsChanged = true;
                }

                latest.setStatus(newStatus);
                // 已在本地发布过资产的保持 imported 步骤
                if (!isLocalImported(latest)) {
                    latest.setCurrentStep(newStep);
                }
                latest.setProgressPercent(newProgress);
                latest.setErrorMessage(StrUtil.maxLength(newError, 1000));
                if (newFinishedAt != null) {
                    latest.setFinishedAt(newFinishedAt);
                }
                if (optionsChanged) {
                    latest.setOptionsJson(options.toString());
                }

                // 完成且本地尚无完整结果时，拉取完整 job 详情与 result_json
                if (resultReady && StrUtil.isBlank(latest.getResultJson())) {
                    JsonNode jobNode = algorithmClient.getJob(algoJobId, ctx);
                    applyFullJobDetail(latest, jobNode);
                }

                jobMapper.updateById(latest);
            } catch (Exception ex) {
                log.warn("[syncFromAlgorithm] localJobId={} algoJobId={} sync failed: {}",
                        latest.getId(), algoJobId, ex.getMessage());
            }
            return latest;
        }
    }

    @Override
    public void triggerRetryOrRun(GeoUrlImportJobDO job) {
        if (job == null || isDemoFrozen(job)) {
            return;
        }
        JSONObject options = parseOptions(job);
        Long algoJobId = options.getLong(OPT_ALGO_JOB_ID);
        String originalStatus = job.getStatus();

        // 若是历史未关联算法任务的本地记录，重新提交到算法服务
        if (algoJobId == null) {
            List<String> outputs = parseOutputs(job);
            String lang = options.getStr(OPT_CONTENT_LANGUAGE, resolveContentLanguage(null));
            GeoUrlImportAlgorithmClient.AlgorithmContext ctx = buildContextForJob(job, options);
            JsonNode algoResp = algorithmClient.createJob(new GeoUrlImportAlgorithmClient.CreateJobRequest(
                    job.getSourceMode(),
                    StrUtil.blankToDefault(job.getNormalizedUrl(), job.getUrl()),
                    job.getPastedContent(),
                    job.getProjectName(),
                    job.getSourceLabel(),
                    job.getNotes(),
                    outputs,
                    lang,
                    true
            ), ctx);
            Long newAlgoJobId = getLong(algoResp, "id");
            if (newAlgoJobId != null) {
                options.set(OPT_ALGO_JOB_ID, newAlgoJobId);
                options.set(OPT_ALGO_LAST_LOG_ID, 0L);
                job.setOptionsJson(options.toString());
            }
            job.setStatus(StrUtil.blankToDefault(getText(algoResp, "status"), "queued"));
            job.setCurrentStep(StrUtil.blankToDefault(getText(algoResp, "current_step"), "queued"));
            job.setProgressPercent(getInt(algoResp, "progress_percent", 0));
            job.setResultJson("");
            job.setErrorMessage("");
            job.setFinishedAt(null);
            jobMapper.updateById(job);
            appendLog(job.getId(), "queued", "info", "geoUrlImport.log.retryQueued", LocalDateTime.now());
            return;
        }

        // 先更新本地状态为 running，立即响应前端；后台线程调用算法断点重试（避免长耗时阻塞 HTTP）
        job.setStatus("running");
        job.setErrorMessage("");
        job.setFinishedAt(null);
        jobMapper.updateById(job);
        appendLog(job.getId(), "queued", "info", "geoUrlImport.log.retryQueued", LocalDateTime.now());

        Long localJobId = job.getId();
        Long tenantId = job.getTenantId() != null ? job.getTenantId() : TenantContextHolder.getTenantId();
        GeoUrlImportAlgorithmClient.AlgorithmContext ctx = buildContextForJob(job, options);
        boolean useRetryEndpoint = "failed".equalsIgnoreCase(originalStatus);

        Thread worker = new Thread(() -> TenantUtils.execute(tenantId, () -> {
            try {
                if (useRetryEndpoint) {
                    algorithmClient.retryJob(algoJobId, ctx);
                } else {
                    algorithmClient.runJob(algoJobId, ctx);
                }
                syncFromAlgorithm(jobMapper.selectById(localJobId));
            } catch (Exception ex) {
                log.warn("[triggerRetryOrRun] localJobId={} algoJobId={} failed: {}",
                        localJobId, algoJobId, ex.getMessage());
                GeoUrlImportJobDO latest = jobMapper.selectById(localJobId);
                if (latest != null) {
                    // 先尝试从算法端同步真实失败原因，若同步不到则直接落 failed
                    syncFromAlgorithm(latest);
                    latest = jobMapper.selectById(localJobId);
                    if (latest != null && !"completed".equals(latest.getStatus()) && !"failed".equals(latest.getStatus())) {
                        latest.setStatus("failed");
                        latest.setErrorMessage(StrUtil.maxLength(ex.getMessage(), 1000));
                        latest.setFinishedAt(LocalDateTime.now());
                        jobMapper.updateById(latest);
                        appendLog(localJobId, latest.getCurrentStep(), "error", "geoUrlImport.log.failed", LocalDateTime.now());
                    }
                }
            }
        }), "geo-url-import-retry-" + localJobId);
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public int processQueuedJobs(int limit) {
        List<GeoUrlImportJobDO> jobs = jobMapper.selectActiveJobs(limit);
        int synced = 0;
        for (GeoUrlImportJobDO job : jobs) {
            try {
                JSONObject options = parseOptions(job);
                if (options.getLong(OPT_ALGO_JOB_ID) != null) {
                    syncFromAlgorithm(job);
                    synced++;
                }
            } catch (Exception ex) {
                log.warn("[processQueuedJobs] job={} sync failed: {}", job.getId(), ex.getMessage());
            }
        }
        return synced;
    }

    private void applyFullJobDetail(GeoUrlImportJobDO job, JsonNode jobNode) {
        if (jobNode == null || jobNode.isNull()) {
            return;
        }
        JsonNode resultNode = jobNode.get("result_json");
        if (resultNode != null && resultNode.isObject() && !resultNode.isEmpty()) {
            JSONObject result = JSONUtil.parseObj(JsonUtils.toJsonString(resultNode));
            JSONObject imp = result.getJSONObject("import");
            if (isLocalImported(job)) {
                imp = imp == null ? new JSONObject() : imp;
                imp.set("status", "imported");
                result.set("import", imp);
            } else if (imp == null) {
                result.set("import", new JSONObject().set("status", "preview"));
            }
            job.setResultJson(result.toString());

            // 回填项目/主题（创建时未填时，从 AI 采集结果提取干净标题）
            if (StrUtil.isBlank(job.getProjectName())) {
                JSONObject analysis = result.getJSONObject("analysis");
                String candidate = resolveAiCandidateTitle(result, analysis, getText(jobNode, "page_title"),
                        job.getSourceDomain());
                if (StrUtil.isNotBlank(candidate)) {
                    job.setProjectName(StrUtil.maxLength(candidate, 128));
                }
            }
        }
        String normalizedUrl = getText(jobNode, "normalized_url");
        if (StrUtil.isNotBlank(normalizedUrl)) {
            job.setNormalizedUrl(normalizedUrl);
        }
        String domain = getText(jobNode, "source_domain");
        if (StrUtil.isNotBlank(domain)) {
            job.setSourceDomain(domain);
        }
        LocalDateTime startedAt = parseAlgoDateTime(getText(jobNode, "started_at"));
        if (startedAt != null) {
            job.setStartedAt(startedAt);
        }
        LocalDateTime finishedAt = parseAlgoDateTime(getText(jobNode, "finished_at"));
        if (finishedAt != null) {
            job.setFinishedAt(finishedAt);
        }
    }

    private long syncLogs(Long localJobId, JsonNode logsNode, long lastLogId) {
        long maxId = lastLogId;
        if (logsNode == null || !logsNode.isArray()) {
            return maxId;
        }
        for (JsonNode item : logsNode) {
            Long algoLogId = getLong(item, "id");
            if (algoLogId == null || algoLogId <= lastLogId) {
                continue;
            }
            String step = StrUtil.blankToDefault(getText(item, "step"), "running");
            String level = StrUtil.blankToDefault(getText(item, "level"), "info");
            String message = StrUtil.blankToDefault(getText(item, "message"), "");
            LocalDateTime createdAt = parseAlgoDateTime(getText(item, "created_at"));
            if (StrUtil.isNotBlank(message)) {
                appendLog(localJobId, step, level, message, createdAt != null ? createdAt : LocalDateTime.now());
            }
            if (algoLogId > maxId) {
                maxId = algoLogId;
            }
        }
        return maxId;
    }

    private boolean isLocalImported(GeoUrlImportJobDO job) {
        if (job == null || StrUtil.isBlank(job.getResultJson())) {
            return false;
        }
        try {
            JSONObject imp = JSONUtil.parseObj(job.getResultJson()).getJSONObject("import");
            return imp != null && "imported".equals(imp.getStr("status"));
        } catch (Exception ex) {
            return false;
        }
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
    public Map<String, Object> commit(GeoUrlImportJobDO job, GeoUrlImportCommitReqVO reqVO) {
        if (StrUtil.isBlank(job.getResultJson())) {
            throw exception(URL_IMPORT_NOT_READY);
        }
        JSONObject result = JSONUtil.parseObj(job.getResultJson());
        JSONObject analysis = result.getJSONObject("analysis");
        if (analysis == null) {
            throw exception(URL_IMPORT_NOT_READY);
        }
        JSONObject importMeta = result.getJSONObject("import");
        if (importMeta == null) {
            importMeta = new JSONObject();
        }
        int previousCommitCount = Math.max(0, importMeta.getInt("commit_count", 0));
        // 兼容旧数据：仅有 status=imported、无 commit_count 时视为已发布过 1 次
        if (previousCommitCount <= 0 && "imported".equals(importMeta.getStr("status"))) {
            previousCommitCount = 1;
        }
        int nextCommitCount = previousCommitCount + 1;

        Long boundKbId = importMeta.getLong("knowledge_base_id");
        Long boundKwLibId = importMeta.getLong("keyword_library_id");
        Long boundTitleLibId = importMeta.getLong("title_library_id");
        GeoKnowledgeBaseDO boundKb = boundKbId != null ? knowledgeBaseMapper.selectById(boundKbId) : null;
        GeoKeywordLibraryDO boundKwLib = boundKwLibId != null ? keywordLibraryMapper.selectById(boundKwLibId) : null;
        GeoTitleLibraryDO boundTitleLib = boundTitleLibId != null ? titleLibraryMapper.selectById(boundTitleLibId) : null;
        // 幽灵指针：目标已删则清空，按首次新建
        if (boundKbId != null && boundKb == null) {
            importMeta.set("knowledge_base_id", null);
            boundKbId = null;
        }
        if (boundKwLibId != null && boundKwLib == null) {
            importMeta.set("keyword_library_id", null);
            boundKwLibId = null;
        }
        if (boundTitleLibId != null && boundTitleLib == null) {
            importMeta.set("title_library_id", null);
            boundTitleLibId = null;
        }
        boolean hadAnyBind = boundKbId != null || boundKwLibId != null || boundTitleLibId != null
                || previousCommitCount > 0;
        boolean overwritten = boundKb != null || boundKwLib != null || boundTitleLib != null;
        boolean reboundAfterMissing = previousCommitCount > 0 && !overwritten
                && boundKb == null && boundKwLib == null && boundTitleLib == null;

        Long aimonitorProjectId = reqVO != null ? reqVO.getAimonitorProjectId() : null;
        boolean includeKnowledge = reqVO == null || reqVO.getIncludeKnowledge() == null
                || Boolean.TRUE.equals(reqVO.getIncludeKnowledge());

        List<String> outputs = parseOutputs(job);
        String baseName = StrUtil.trim(job.getProjectName());
        if (StrUtil.isBlank(baseName)) {
            baseName = resolveAiCandidateTitle(result, analysis, null, job.getSourceDomain());
            if (StrUtil.isBlank(baseName)) {
                baseName = "Imported";
            }
            // 用户未填项目/主题时，将项目/主题同步更新为采集提炼标题
            job.setProjectName(StrUtil.maxLength(baseName, 128));
        }

        // 再次发布覆盖：始终用同一 baseName，不再追加 ·N
        String knowledgeName = "";
        String keywordName = buildTypedLibraryName(baseName, "关键词库");
        String titleName = buildTypedLibraryName(baseName, "标题库");
        int keywordCount = 0;
        int titleCount = 0;
        Long knowledgeBaseId = boundKbId;
        Long keywordLibraryId = boundKwLibId;
        Long titleLibraryId = boundTitleLibId;

        List<String> keywordsToCommit = resolveSelectedStrings(
                reqVO != null ? reqVO.getSelectedKeywords() : null,
                analysis.getJSONArray("keywords"));
        List<String> titlesToCommit = resolveSelectedStrings(
                reqVO != null ? reqVO.getSelectedTitles() : null,
                analysis.getJSONArray("titles"));

        try {
            if (includeKnowledge && outputs.contains("knowledge") && StrUtil.isNotBlank(analysis.getStr("knowledge_markdown"))) {
                knowledgeName = buildTypedLibraryName(baseName, "知识库");
                String content = analysis.getStr("knowledge_markdown");
                int charCount = content != null ? content.length() : 0;
                // 与知识库手工创建口径一致：去 HTML 后的纯文本长度，列表「N 字」读 wordCount
                int wordCount = countKnowledgeWords(content);
                if (boundKb != null) {
                    boundKb.setName(knowledgeName);
                    boundKb.setContent(content);
                    boundKb.setCharacterCount(charCount);
                    boundKb.setWordCount(wordCount);
                    boundKb.setReviewStatus("draft");
                    // 再次发布不改已有监测绑定；首次写入才用请求里的 aimonitorProjectId
                    knowledgeBaseMapper.updateById(boundKb);
                    knowledgeBaseId = boundKb.getId();
                } else {
                    GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
                    kb.setName(knowledgeName);
                    kb.setDescription("");
                    kb.setContent(content);
                    kb.setFileType("markdown");
                    kb.setAimonitorProjectId(aimonitorProjectId);
                    kb.setSourceName(baseName);
                    kb.setSourceUrl(job.getNormalizedUrl());
                    kb.setSourceType("url_import");
                    kb.setReviewStatus("draft");
                    kb.setRiskLevel("low");
                    kb.setCharacterCount(charCount);
                    kb.setWordCount(wordCount);
                    kb.setChunkCount(0);
                    kb.setVectorizedChunkCount(0);
                    knowledgeBaseMapper.insert(kb);
                    knowledgeBaseId = kb.getId();
                }
                try {
                    knowledgeBaseService.refreshChunks(knowledgeBaseId);
                } catch (Exception chunkEx) {
                    log.warn("[commit][jobId={} kbId={}] 知识库自动切片失败，已保留知识库记录",
                            job.getId(), knowledgeBaseId, chunkEx);
                }
            }

            if (outputs.contains("keywords") && !keywordsToCommit.isEmpty()) {
                boolean isPasted = "pasted".equals(job.getSourceMode());
                GeoKeywordLibraryDO lib;
                if (boundKwLib != null) {
                    lib = boundKwLib;
                    lib.setName(keywordName);
                    keywordMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GeoKeywordDO>()
                            .eq(GeoKeywordDO::getLibraryId, lib.getId()));
                } else {
                    lib = new GeoKeywordLibraryDO();
                    lib.setName(keywordName);
                    lib.setSource(isPasted ? "pasted_import" : "url_import");
                    lib.setDescription("");
                    lib.setAimonitorProjectId(aimonitorProjectId);
                    lib.setKeywordCount(0);
                    keywordLibraryMapper.insert(lib);
                }
                keywordLibraryId = lib.getId();
                for (String name : keywordsToCommit) {
                    GeoKeywordDO kw = new GeoKeywordDO();
                    kw.setLibraryId(lib.getId());
                    kw.setName(name);
                    keywordMapper.insert(kw);
                    keywordCount++;
                }
                lib.setKeywordCount(keywordCount);
                keywordLibraryMapper.updateById(lib);
            }

            if (outputs.contains("titles") && !titlesToCommit.isEmpty()) {
                boolean isPasted = "pasted".equals(job.getSourceMode());
                // 标题库 keywordLibraryId 指向本次关键词库（若本轮未勾选词库则沿用绑定）
                Long titleKwLibId = keywordLibraryId != null ? keywordLibraryId : boundKwLibId;
                GeoTitleLibraryDO lib;
                if (boundTitleLib != null) {
                    lib = boundTitleLib;
                    lib.setName(titleName);
                    lib.setKeywordLibraryId(titleKwLibId);
                    titleMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GeoTitleDO>()
                            .eq(GeoTitleDO::getLibraryId, lib.getId()));
                } else {
                    lib = new GeoTitleLibraryDO();
                    lib.setName(titleName);
                    lib.setSource(isPasted ? "pasted_import" : "url_import");
                    lib.setDescription("");
                    lib.setAimonitorProjectId(aimonitorProjectId);
                    lib.setTitleCount(0);
                    lib.setKeywordLibraryId(titleKwLibId);
                    lib.setIsAiGenerated(true);
                    titleLibraryMapper.insert(lib);
                }
                titleLibraryId = lib.getId();
                for (String title : titlesToCommit) {
                    GeoTitleDO row = new GeoTitleDO();
                    row.setLibraryId(lib.getId());
                    row.setTitle(title);
                    row.setIsAiGenerated(true);
                    titleMapper.insert(row);
                    titleCount++;
                }
                lib.setTitleCount(titleCount);
                titleLibraryMapper.updateById(lib);
            }
        } catch (Exception ex) {
            log.warn("[commit][jobId={}] 发布资产库失败", job.getId(), ex);
            throw exception(URL_IMPORT_COMMIT_FAILED);
        }

        // 仅回写本次勾选创建/覆盖的 id；未勾选的保留原绑定
        if (knowledgeBaseId != null) {
            importMeta.set("knowledge_base_id", knowledgeBaseId);
        }
        if (keywordLibraryId != null) {
            importMeta.set("keyword_library_id", keywordLibraryId);
        }
        if (titleLibraryId != null) {
            importMeta.set("title_library_id", titleLibraryId);
        }
        importMeta.set("status", "imported");
        importMeta.set("commit_count", nextCommitCount);
        importMeta.set("last_committed_at", LocalDateTime.now().toString());
        result.set("import", importMeta);
        job.setResultJson(result.toString());
        job.setCurrentStep("imported");
        jobMapper.updateById(job);
        appendLog(job.getId(), "imported", "info",
                hadAnyBind ? "geoUrlImport.log.republishDone" : "geoUrlImport.log.commitDone",
                LocalDateTime.now());

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("knowledge_base", knowledgeName);
        summary.put("knowledge_base_id", knowledgeBaseId);
        summary.put("keyword_library_id", keywordLibraryId);
        summary.put("title_library_id", titleLibraryId);
        summary.put("keywords", keywordCount);
        summary.put("titles", titleCount);
        summary.put("republish", hadAnyBind);
        summary.put("overwritten", overwritten);
        summary.put("rebound_after_missing", reboundAfterMissing);
        summary.put("commit_count", nextCommitCount);
        return summary;
    }

    /**
     * 从 AI 采集结果中提取可用作项目/主题的干净标题：
     * 优先网页标题（page_title / crawl.title），其次剥离库类型后缀的 analysis.library_name，最后回退域名。
     */
    private String resolveAiCandidateTitle(JSONObject result, JSONObject analysis, String pageTitle, String sourceDomain) {
        String candidate = StrUtil.trim(pageTitle);
        if (StrUtil.isBlank(candidate) && result != null) {
            JSONObject crawl = result.getJSONObject("crawl");
            if (crawl != null) {
                candidate = StrUtil.trim(crawl.getStr("title"));
            }
            if (StrUtil.isBlank(candidate)) {
                candidate = StrUtil.trim(result.getStr("page_title"));
            }
        }
        if (StrUtil.isBlank(candidate) && analysis != null) {
            candidate = stripLibrarySuffix(analysis.getStr("library_name"));
        }
        if (StrUtil.isBlank(candidate)) {
            candidate = StrUtil.trim(sourceDomain);
        }
        return StrUtil.maxLength(StrUtil.blankToDefault(candidate, ""), 120);
    }

    /** 与 GeoKnowledgeBaseServiceImpl#countWords 同口径：去 HTML 后的纯文本长度 */
    private static int countKnowledgeWords(String content) {
        if (StrUtil.isBlank(content)) {
            return 0;
        }
        return content.replaceAll("<[^>]+>", "").trim().length();
    }

    private String stripLibrarySuffix(String raw) {
        String s = StrUtil.trim(raw);
        if (StrUtil.isBlank(s)) {
            return "";
        }
        String[] suffixes = {"证据库", "知识库", "关键词库", "标题库", "素材库"};
        for (String suffix : suffixes) {
            if (s.endsWith(suffix)) {
                s = StrUtil.trim(s.substring(0, s.length() - suffix.length()));
                s = s.replaceAll("[\\s\\-–—_·|]+$", "");
                break;
            }
        }
        return s;
    }

    private String buildTypedLibraryName(String baseName, String suffix) {
        String cleanBase = stripLibrarySuffix(baseName);
        if (StrUtil.isBlank(cleanBase)) {
            cleanBase = StrUtil.blankToDefault(StrUtil.trim(baseName), "Imported");
        }
        String combined = cleanBase.endsWith(suffix) ? cleanBase : cleanBase + suffix;
        return StrUtil.maxLength(combined, 128);
    }

    private List<String> resolveSelectedStrings(List<String> selected, JSONArray fallback) {
        java.util.LinkedHashSet<String> dedup = new java.util.LinkedHashSet<>();
        if (selected != null) {
            for (String item : selected) {
                String trimmed = StrUtil.trim(item);
                if (StrUtil.isNotEmpty(trimmed)) {
                    dedup.add(trimmed);
                }
            }
            return List.copyOf(dedup);
        }
        if (fallback != null) {
            for (Object item : fallback) {
                String trimmed = StrUtil.trim(String.valueOf(item));
                if (StrUtil.isNotEmpty(trimmed)) {
                    dedup.add(trimmed);
                }
            }
        }
        return List.copyOf(dedup);
    }

    private GeoUrlImportAlgorithmClient.AlgorithmContext buildCurrentContext(String contentLanguage) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String adminName = userId != null ? "user-" + userId : "admin";
        return new GeoUrlImportAlgorithmClient.AlgorithmContext(
                tenantId != null && tenantId >= 1 ? tenantId : 1L,
                userId != null && userId >= 1 ? userId : 1L,
                adminName,
                contentLanguage
        );
    }

    private GeoUrlImportAlgorithmClient.AlgorithmContext buildContextForJob(GeoUrlImportJobDO job, JSONObject options) {
        Long tenantId = job.getTenantId() != null && job.getTenantId() >= 1
                ? job.getTenantId() : TenantContextHolder.getTenantId();
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null && StrUtil.isNumeric(job.getCreator())) {
            userId = Long.parseLong(job.getCreator());
        }
        String adminName = userId != null ? "user-" + userId : "admin";
        String lang = options.getStr(OPT_CONTENT_LANGUAGE);
        return new GeoUrlImportAlgorithmClient.AlgorithmContext(
                tenantId != null && tenantId >= 1 ? tenantId : 1L,
                userId != null && userId >= 1 ? userId : 1L,
                adminName,
                lang
        );
    }

    private static String resolveContentLanguage(String explicitLanguage) {
        if (StrUtil.isNotBlank(explicitLanguage)) {
            return explicitLanguage.trim();
        }
        return AlgorithmHttpClient.isChineseLocale() ? "zh-CN" : "en-US";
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

    private void appendLog(Long jobId, String step, String level, String message, LocalDateTime createTime) {
        GeoUrlImportJobLogDO logRow = new GeoUrlImportJobLogDO();
        logRow.setJobId(jobId);
        logRow.setStep(StrUtil.maxLength(StrUtil.blankToDefault(step, "running"), 50));
        logRow.setLevel(StrUtil.maxLength(StrUtil.blankToDefault(level, "info"), 20));
        logRow.setMessage(StrUtil.maxLength(message, 2000));
        if (createTime != null) {
            logRow.setCreateTime(createTime);
        }
        jobLogMapper.insert(logRow);
    }

    private static String getText(JsonNode node, String field) {
        return JsonUtils.getText(node, field);
    }

    private static Long getLong(JsonNode node, String field) {
        if (node == null || !node.has(field) || node.get(field).isNull()) {
            return null;
        }
        JsonNode val = node.get(field);
        if (val.isIntegralNumber()) {
            return val.asLong();
        }
        String text = JsonUtils.getText(node, field);
        if (StrUtil.isBlank(text)) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static int getInt(JsonNode node, String field, int defaultVal) {
        if (node == null || !node.has(field) || node.get(field).isNull()) {
            return defaultVal;
        }
        return node.get(field).asInt(defaultVal);
    }

    private static boolean getBool(JsonNode node, String field) {
        return node != null && node.has(field) && !node.get(field).isNull() && node.get(field).asBoolean(false);
    }

    /**
     * 解析算法返回的 ISO-8601 时间（无时区后缀时按 UTC 转 Asia/Shanghai）。
     */
    private static LocalDateTime parseAlgoDateTime(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        String s = text.trim();
        try {
            if (s.endsWith("Z") || s.matches(".*[+-]\\d{2}:?\\d{2}$")) {
                return OffsetDateTime.parse(s).atZoneSameInstant(SYSTEM_ZONE).toLocalDateTime();
            }
            return LocalDateTime.parse(s).atZone(ZoneOffset.UTC).withZoneSameInstant(SYSTEM_ZONE).toLocalDateTime();
        } catch (Exception ex) {
            return null;
        }
    }

}
