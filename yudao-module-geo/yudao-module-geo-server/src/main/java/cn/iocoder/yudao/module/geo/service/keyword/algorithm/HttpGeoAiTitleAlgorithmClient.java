package cn.iocoder.yudao.module.geo.service.keyword.algorithm;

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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.AI_TITLE_ALGORITHM_CALL_FAILED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.AI_TITLE_ALGORITHM_NOT_CONFIGURED;

/**
 * GEO AI 批量生成标题算法 HTTP 客户端（对接 fz-content `/api/v1/keyword-libraries`）。
 * <p>由于平台关键词库维护在 Overall 本库，预览时按需在算法侧创建临时关键词库并导入选中关键词，
 * 调用 `/ai-titles/preview` 获取 LLM 候选标题后在 finally 中清理临时库。</p>
 */
@Component
@Slf4j
public class HttpGeoAiTitleAlgorithmClient implements GeoAiTitleAlgorithmClient {

    private static final String BASE_PATH = "/api/v1/keyword-libraries";
    private static final Duration TIMEOUT_SHORT = Duration.ofSeconds(30);
    private static final Duration TIMEOUT_PREVIEW = Duration.ofMinutes(3);

    @Resource
    private AlgorithmEndpointRegistry endpointRegistry;
    @Resource
    private AlgorithmHttpClient algorithmHttpClient;

    @Override
    public void assertConfigured() {
        if (endpointRegistry.find(AlgorithmEndpointRegistry.GEO_CONTENT).isEmpty()) {
            throw exception(AI_TITLE_ALGORITHM_NOT_CONFIGURED);
        }
    }

    @Override
    public PreviewResult previewAiTitles(PreviewRequest request, AlgorithmContext context) {
        assertConfigured();
        Map<String, String> headers = buildHeaders(context);
        Long tempLibraryId = null;
        try {
            // 1. 在算法侧创建临时关键词库
            String tempName = StrUtil.maxLength(
                    StrUtil.blankToDefault(StrUtil.trim(request.libraryName()), "ai-titles")
                            + "-tmp-" + UUID.randomUUID().toString().substring(0, 8),
                    100
            );
            Map<String, Object> createBody = new LinkedHashMap<>();
            createBody.put("name", tempName);
            createBody.put("description", "ephemeral keyword library for Overall AI title preview");
            JsonNode created = execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT, BASE_PATH, createBody, headers, TIMEOUT_SHORT
            ), "createTempKeywordLibrary");
            tempLibraryId = created != null && created.hasNonNull("id") ? created.get("id").asLong() : null;
            if (tempLibraryId == null || tempLibraryId <= 0) {
                log.warn("[HttpGeoAiTitleAlgorithmClient] createTempKeywordLibrary returned no id: {}", created);
                throw exception(AI_TITLE_ALGORITHM_CALL_FAILED);
            }

            // 2. 批量导入选中的关键词
            Long algoLibId = tempLibraryId;
            String keywordsText = String.join("\n", request.keywords());
            Map<String, Object> importBody = Map.of("keywords_text", keywordsText);
            execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    BASE_PATH + "/" + algoLibId + "/import",
                    importBody,
                    headers,
                    TIMEOUT_SHORT
            ), "importTempKeywords");

            // 3. 拉取算法侧关键词 ID 列表
            JsonNode detail = execute(() -> algorithmHttpClient.get(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    BASE_PATH + "/" + algoLibId,
                    Map.of("page", "1", "per_page", "100"),
                    headers
            ), "listTempKeywords");
            List<Long> algoKeywordIds = new ArrayList<>();
            if (detail != null && detail.has("keywords") && detail.get("keywords").isArray()) {
                for (JsonNode kwNode : detail.get("keywords")) {
                    if (kwNode.hasNonNull("id")) {
                        algoKeywordIds.add(kwNode.get("id").asLong());
                    }
                    if (algoKeywordIds.size() >= 50) {
                        break;
                    }
                }
            }
            if (algoKeywordIds.isEmpty()) {
                log.warn("[HttpGeoAiTitleAlgorithmClient] no imported keyword ids found for algoLibId={}", algoLibId);
                throw exception(AI_TITLE_ALGORITHM_CALL_FAILED);
            }

            // 4. 调用 AI 标题预览接口
            Map<String, Object> previewBody = new LinkedHashMap<>();
            previewBody.put("keyword_ids", algoKeywordIds);
            previewBody.put("question_title_id", null);
            previewBody.put("title_count", request.titleCount());
            previewBody.put("title_style", StrUtil.blankToDefault(request.titleStyle(), "seo"));
            previewBody.put("custom_prompt", StrUtil.nullToEmpty(request.customPrompt()));
            if (StrUtil.isNotBlank(request.language())) {
                previewBody.put("language", request.language().trim());
            }
            JsonNode previewResp = execute(() -> algorithmHttpClient.post(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    BASE_PATH + "/" + algoLibId + "/ai-titles/preview",
                    previewBody,
                    headers,
                    TIMEOUT_PREVIEW
            ), "previewAiTitles");

            return parsePreviewResponse(previewResp, request.language());
        } finally {
            // 5. 清理临时关键词库（失败仅记录日志，不覆盖主流程结果）
            if (tempLibraryId != null && tempLibraryId > 0) {
                try {
                    algorithmHttpClient.exchange(
                            AlgorithmEndpointRegistry.GEO_CONTENT,
                            "DELETE",
                            BASE_PATH + "/" + tempLibraryId,
                            null,
                            headers,
                            TIMEOUT_SHORT
                    );
                } catch (Exception ex) {
                    log.warn("[HttpGeoAiTitleAlgorithmClient] cleanup temp keyword library {} failed: {}",
                            tempLibraryId, ex.getMessage());
                }
            }
        }
    }

    private PreviewResult parsePreviewResponse(JsonNode root, String fallbackLanguage) {
        if (root == null) {
            throw exception(AI_TITLE_ALGORITHM_CALL_FAILED);
        }
        String language = root.hasNonNull("language") ? root.get("language").asText() : StrUtil.nullToEmpty(fallbackLanguage);
        boolean fallbackUsed = root.hasNonNull("fallback_used") && root.get("fallback_used").asBoolean(false);
        List<PreviewCandidate> candidates = new ArrayList<>();
        JsonNode listNode = root.get("candidates");
        if (listNode != null && listNode.isArray()) {
            for (JsonNode item : listNode) {
                String text = item.hasNonNull("text") ? item.get("text").asText()
                        : (item.hasNonNull("title") ? item.get("title").asText() : "");
                String keyword = item.hasNonNull("keyword") ? item.get("keyword").asText() : "";
                candidates.add(new PreviewCandidate(text, keyword));
            }
        }
        return new PreviewResult(language, fallbackUsed, candidates);
    }

    private Map<String, String> buildHeaders(AlgorithmContext context) {
        Map<String, String> headers = new LinkedHashMap<>();
        long tenantId = (context != null && context.tenantId() != null && context.tenantId() >= 1)
                ? context.tenantId() : 1L;
        long adminId = (context != null && context.adminId() != null && context.adminId() >= 1)
                ? context.adminId() : 1L;
        String adminName = (context != null && StrUtil.isNotBlank(context.adminName()))
                ? StrUtil.maxLength(context.adminName().trim(), 100) : "admin";
        headers.put("X-Tenant-Id", String.valueOf(tenantId));
        headers.put("X-Admin-Id", String.valueOf(adminId));
        headers.put("X-Admin-Name", adminName);
        if (context != null && StrUtil.isNotBlank(context.contentLanguage())) {
            headers.put("X-Content-Language", context.contentLanguage().trim());
        }
        AlgorithmEndpointProperties.Endpoint ep = endpointRegistry
                .find(AlgorithmEndpointRegistry.GEO_CONTENT).orElse(null);
        if (ep != null && StrUtil.isNotBlank(ep.getApiToken())) {
            headers.put("Authorization", "Bearer " + ep.getApiToken().trim());
        }
        return headers;
    }

    private JsonNode execute(java.util.function.Supplier<JsonNode> supplier, String action) {
        try {
            return supplier.get();
        } catch (AlgorithmHttpException ex) {
            log.warn("[HttpGeoAiTitleAlgorithmClient][{}] HTTP {} detail={}",
                    action, ex.getStatusCode(), StrUtil.nullToEmpty(ex.getMessage()));
            throw exception(AI_TITLE_ALGORITHM_CALL_FAILED);
        }
    }

}
