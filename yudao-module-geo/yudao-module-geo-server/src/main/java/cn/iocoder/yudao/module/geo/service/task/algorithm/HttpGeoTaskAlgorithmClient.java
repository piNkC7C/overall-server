package cn.iocoder.yudao.module.geo.service.task.algorithm;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointProperties;
import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointRegistry;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_WECHAT_HTML_FAILED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_ALGORITHM_CALL_FAILED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_ALGORITHM_NOT_CONFIGURED;

/**
 * GEO 内容生产与文章导出算法 HTTP 客户端（对接 fz-content `/api/v1/tasks` 与 `/api/v1/articles`）。
 * <p>由于任务、标题库、文章主数据均维护在 Overall 本库，单次生成时在算法侧创建临时标题库与临时任务，
 * 复用已同步的知识库编号调用 `/run-now` 获取生成初稿并在 finally 中清理临时资源。</p>
 */
@Component
@Slf4j
public class HttpGeoTaskAlgorithmClient implements GeoTaskAlgorithmClient {

    private static final Duration TIMEOUT_SHORT = Duration.ofSeconds(30);
    private static final Duration TIMEOUT_GENERATE = Duration.ofMinutes(4);

    @Resource
    private AlgorithmEndpointRegistry endpointRegistry;
    @Resource
    private AlgorithmHttpClient algorithmHttpClient;

    @Override
    public boolean isConfigured() {
        return endpointRegistry.find(AlgorithmEndpointRegistry.GEO_CONTENT).isPresent();
    }

    @Override
    public void assertConfigured() {
        if (!isConfigured()) {
            throw exception(TASK_ALGORITHM_NOT_CONFIGURED);
        }
    }

    @Override
    public GenerateResult generateArticle(GenerateRequest request, AlgorithmContext context) {
        assertConfigured();
        Map<String, String> headers = buildHeaders(context);
        Long tempTitleLibId = null;
        Long tempTaskId = null;
        Long tempArticleId = null;
        try {
            // 1. 确保算法侧存在至少一个同步栏目与作者（fz-content 任务前置校验）
            Long algoCategoryId = ensureDefaultCategory(headers);
            Long algoAuthorId = ensureDefaultAuthor(headers);

            // 2. 创建临时标题库并写入本次选中的标题与关键词
            String suffix = UUID.randomUUID().toString().substring(0, 8);
            Map<String, Object> libBody = new LinkedHashMap<>();
            libBody.put("name", StrUtil.maxLength("overall-task-tmp-" + suffix, 100));
            libBody.put("description", "ephemeral title library for Overall content generation");
            JsonNode createdLib = execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT, "/api/v1/title-libraries", libBody, headers, TIMEOUT_SHORT
            ), "createTempTitleLibrary");
            tempTitleLibId = createdLib != null && createdLib.hasNonNull("id") ? createdLib.get("id").asLong() : null;
            if (tempTitleLibId == null || tempTitleLibId <= 0) {
                throw exception(TASK_ALGORITHM_CALL_FAILED);
            }

            Map<String, Object> titleBody = new LinkedHashMap<>();
            titleBody.put("title", StrUtil.trim(request.title()));
            titleBody.put("keyword", StrUtil.nullToEmpty(StrUtil.trim(request.keyword())));
            Long algoTitleLibId = tempTitleLibId;
            execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    "/api/v1/title-libraries/" + algoTitleLibId + "/titles",
                    titleBody,
                    headers,
                    TIMEOUT_SHORT
            ), "addTempTitle");

            // 3. 创建临时内容生产任务
            Map<String, Object> taskBody = new LinkedHashMap<>();
            taskBody.put("name", StrUtil.maxLength(StrUtil.blankToDefault(StrUtil.trim(request.taskName()), "overall-task") + "-" + suffix, 120));
            taskBody.put("title_library_id", algoTitleLibId);
            taskBody.put("image_library_id", null);
            taskBody.put("image_count", 0);
            if (StrUtil.isNotBlank(request.promptTemplate())) {
                taskBody.put("prompt_template", request.promptTemplate());
            }
            if (StrUtil.isNotBlank(request.systemPrompt())) {
                taskBody.put("system_prompt", request.systemPrompt());
            }
            if (StrUtil.isNotBlank(request.language())) {
                taskBody.put("language", request.language().trim());
            }
            if (algoAuthorId != null) {
                taskBody.put("author_id", algoAuthorId);
            }
            List<Long> algoKbIds = request.algorithmKnowledgeBaseIds() == null
                    ? List.of()
                    : request.algorithmKnowledgeBaseIds().stream().filter(id -> id != null && id > 0).limit(5).toList();
            if (!algoKbIds.isEmpty()) {
                taskBody.put("knowledge_base_id", algoKbIds.get(0));
                taskBody.put("knowledge_base_ids", algoKbIds);
            }
            taskBody.put("category_mode", algoCategoryId != null ? "fixed" : "smart");
            taskBody.put("fixed_category_id", algoCategoryId);
            taskBody.put("need_review", true);
            taskBody.put("publish_interval_minutes", 60);
            taskBody.put("article_limit", 1);
            taskBody.put("draft_limit", 5);
            taskBody.put("is_loop", false);
            taskBody.put("status", "paused");

            JsonNode createdTask = execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT, "/api/v1/tasks", taskBody, headers, TIMEOUT_SHORT
            ), "createTempTask");
            tempTaskId = createdTask != null && createdTask.hasNonNull("id") ? createdTask.get("id").asLong() : null;
            if (tempTaskId == null || tempTaskId <= 0) {
                throw exception(TASK_ALGORITHM_CALL_FAILED);
            }

            // 4. 同步试跑一轮生成文章；run-now 要求任务已启动，先启动但不入队，避免算法侧 worker 抢跑
            Long algoTaskId = tempTaskId;
            execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    "/api/v1/tasks/" + algoTaskId + "/start",
                    Map.of("enqueue_now", false),
                    headers,
                    TIMEOUT_SHORT
            ), "startTempTask");
            String runPath = "/api/v1/tasks/" + algoTaskId + "/run-now";
            if (StrUtil.isNotBlank(request.language())) {
                runPath += "?language=" + request.language().trim();
            }
            String finalRunPath = runPath;
            JsonNode runResp = execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT, finalRunPath, Map.of(), headers, TIMEOUT_GENERATE
            ), "runTempTask");

            JsonNode resultNode = runResp != null ? runResp.get("result") : null;
            tempArticleId = resultNode != null && resultNode.hasNonNull("article_id")
                    ? resultNode.get("article_id").asLong() : null;
            if (tempArticleId == null || tempArticleId <= 0) {
                log.warn("[HttpGeoTaskAlgorithmClient] run-now returned no article_id: {}", runResp);
                throw exception(TASK_ALGORITHM_CALL_FAILED);
            }

            // 5. 拉取生成后的文章详情
            Long algoArticleId = tempArticleId;
            JsonNode articleResp = execute(() -> algorithmHttpClient.get(
                    AlgorithmEndpointRegistry.GEO_CONTENT, "/api/v1/articles/" + algoArticleId, headers
            ), "getTempArticle");
            JsonNode artNode = articleResp != null && articleResp.has("article")
                    ? articleResp.get("article") : articleResp;
            if (artNode == null || artNode.isNull()) {
                throw exception(TASK_ALGORITHM_CALL_FAILED);
            }
            return new GenerateResult(
                    StrUtil.blankToDefault(textOrEmpty(artNode, "title"), StrUtil.trim(request.title())),
                    textOrEmpty(artNode, "slug"),
                    textOrEmpty(artNode, "excerpt"),
                    textOrEmpty(artNode, "content"),
                    textOrEmpty(artNode, "keywords"),
                    textOrEmpty(artNode, "meta_description"),
                    StrUtil.blankToDefault(textOrEmpty(artNode, "locale"), StrUtil.blankToDefault(request.language(), "en-US"))
            );
        } finally {
            cleanupTempResources(tempTaskId, tempTitleLibId, tempArticleId, headers);
        }
    }

    @Override
    public WechatHtmlResult exportWechatHtml(String markdownContent, AlgorithmContext context) {
        assertConfigured();
        Map<String, String> headers = buildHeaders(context);
        try {
            JsonNode resp = algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    "/api/v1/articles/editor/wechat-html",
                    Map.of("content", StrUtil.nullToEmpty(markdownContent)),
                    headers,
                    TIMEOUT_SHORT
            );
            return new WechatHtmlResult(
                    textOrEmpty(resp, "html"),
                    textOrEmpty(resp, "plain")
            );
        } catch (AlgorithmHttpException ex) {
            log.warn("[HttpGeoTaskAlgorithmClient] exportWechatHtml failed status={} detail={}",
                    ex.getStatusCode(), StrUtil.nullToEmpty(ex.getMessage()));
            throw exception(ARTICLE_WECHAT_HTML_FAILED);
        } catch (Exception ex) {
            log.warn("[HttpGeoTaskAlgorithmClient] exportWechatHtml unexpected error: {}", ex.getMessage());
            throw exception(ARTICLE_WECHAT_HTML_FAILED);
        }
    }

    private Long ensureDefaultCategory(Map<String, String> headers) {
        try {
            JsonNode resp = algorithmHttpClient.get(
                    AlgorithmEndpointRegistry.GEO_CONTENT, "/api/v1/categories", headers
            );
            JsonNode items = resp != null ? resp.get("items") : null;
            if (items != null && items.isArray() && !items.isEmpty() && items.get(0).hasNonNull("id")) {
                return items.get(0).get("id").asLong();
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("name", "General");
            body.put("description", "Default category for Overall content generation");
            body.put("sync_to_site", true);
            JsonNode created = algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT, "/api/v1/content-categories", body, headers, TIMEOUT_SHORT
            );
            if (created != null && created.hasNonNull("site_category_id")) {
                return created.get("site_category_id").asLong();
            }
        } catch (Exception ex) {
            log.debug("[HttpGeoTaskAlgorithmClient] ensureDefaultCategory warning: {}", ex.getMessage());
        }
        return null;
    }

    private Long ensureDefaultAuthor(Map<String, String> headers) {
        try {
            JsonNode resp = algorithmHttpClient.get(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    "/api/v1/authors",
                    Map.of("page", "1", "per_page", "1"),
                    headers
            );
            JsonNode items = resp != null ? resp.get("items") : null;
            if (items != null && items.isArray() && !items.isEmpty() && items.get(0).hasNonNull("id")) {
                return items.get(0).get("id").asLong();
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("name", "Editorial Team");
            body.put("bio", "Default author for Overall content generation");
            JsonNode created = algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT, "/api/v1/authors", body, headers, TIMEOUT_SHORT
            );
            if (created != null && created.hasNonNull("id")) {
                return created.get("id").asLong();
            }
        } catch (Exception ex) {
            log.debug("[HttpGeoTaskAlgorithmClient] ensureDefaultAuthor warning: {}", ex.getMessage());
        }
        return null;
    }

    private void cleanupTempResources(Long taskId, Long titleLibId, Long articleId, Map<String, String> headers) {
        if (articleId != null && articleId > 0) {
            try {
                algorithmHttpClient.post(
                        AlgorithmEndpointRegistry.GEO_CONTENT,
                        "/api/v1/articles/batch/delete",
                        Map.of("article_ids", List.of(articleId)),
                        headers,
                        TIMEOUT_SHORT
                );
                algorithmHttpClient.post(
                        AlgorithmEndpointRegistry.GEO_CONTENT,
                        "/api/v1/articles/" + articleId + "/force-delete",
                        Map.of(),
                        headers,
                        TIMEOUT_SHORT
                );
            } catch (Exception ex) {
                log.debug("[HttpGeoTaskAlgorithmClient] cleanup temp article {} ignored: {}", articleId, ex.getMessage());
            }
        }
        if (taskId != null && taskId > 0) {
            try {
                algorithmHttpClient.exchange(
                        AlgorithmEndpointRegistry.GEO_CONTENT,
                        "DELETE",
                        "/api/v1/tasks/" + taskId,
                        null,
                        headers
                );
            } catch (Exception ex) {
                log.debug("[HttpGeoTaskAlgorithmClient] cleanup temp task {} ignored: {}", taskId, ex.getMessage());
            }
        }
        if (titleLibId != null && titleLibId > 0) {
            try {
                algorithmHttpClient.exchange(
                        AlgorithmEndpointRegistry.GEO_CONTENT,
                        "DELETE",
                        "/api/v1/title-libraries/" + titleLibId,
                        null,
                        headers
                );
            } catch (Exception ex) {
                log.debug("[HttpGeoTaskAlgorithmClient] cleanup temp titleLib {} ignored: {}", titleLibId, ex.getMessage());
            }
        }
    }

    private JsonNode execute(java.util.function.Supplier<JsonNode> supplier, String action) {
        try {
            return supplier.get();
        } catch (AlgorithmHttpException ex) {
            log.warn("[HttpGeoTaskAlgorithmClient] {} failed status={} detail={}",
                    action, ex.getStatusCode(), StrUtil.nullToEmpty(ex.getMessage()));
            throw exception(TASK_ALGORITHM_CALL_FAILED);
        } catch (Exception ex) {
            if (ex.getClass().getName().contains("ServiceException")) {
                throw (RuntimeException) ex;
            }
            log.warn("[HttpGeoTaskAlgorithmClient] {} unexpected error: {}", action, ex.getMessage());
            throw exception(TASK_ALGORITHM_CALL_FAILED);
        }
    }

    private Map<String, String> buildHeaders(AlgorithmContext context) {
        Map<String, String> headers = new LinkedHashMap<>();
        long tenantId = context != null && context.tenantId() != null && context.tenantId() > 0 ? context.tenantId() : 1L;
        long adminId = context != null && context.adminId() != null && context.adminId() > 0 ? context.adminId() : 1L;
        String adminName = context != null && StrUtil.isNotBlank(context.adminName()) ? context.adminName().trim() : "admin";
        headers.put("X-Tenant-Id", String.valueOf(tenantId));
        headers.put("X-Admin-Id", String.valueOf(adminId));
        headers.put("X-Admin-Name", StrUtil.maxLength(adminName, 100));
        if (context != null && StrUtil.isNotBlank(context.contentLanguage())) {
            headers.put("X-Content-Language", context.contentLanguage().trim());
        }
        AlgorithmEndpointProperties.Endpoint ep = endpointRegistry.find(AlgorithmEndpointRegistry.GEO_CONTENT).orElse(null);
        if (ep != null && StrUtil.isNotBlank(ep.getApiToken())) {
            headers.put("Authorization", "Bearer " + ep.getApiToken().trim());
        }
        return headers;
    }

    private static String textOrEmpty(JsonNode node, String field) {
        if (node == null || !node.hasNonNull(field)) {
            return "";
        }
        return node.get(field).asText("");
    }

}
