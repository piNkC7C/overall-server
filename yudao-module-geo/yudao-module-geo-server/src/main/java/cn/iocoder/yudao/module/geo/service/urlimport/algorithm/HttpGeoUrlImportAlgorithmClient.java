package cn.iocoder.yudao.module.geo.service.urlimport.algorithm;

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
import java.util.Locale;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.URL_IMPORT_ALGORITHM_CALL_FAILED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.URL_IMPORT_ALGORITHM_NOT_CONFIGURED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.URL_IMPORT_INVALID_URL;

/**
 * GEO AI 采集算法 HTTP 客户端（对接 fz-content `/api/v1/url-import`）。
 */
@Component
@Slf4j
public class HttpGeoUrlImportAlgorithmClient implements GeoUrlImportAlgorithmClient {

    private static final String BASE_PATH = "/api/v1/url-import";
    private static final Duration TIMEOUT_CREATE = Duration.ofSeconds(30);
    private static final Duration TIMEOUT_QUERY = Duration.ofSeconds(30);
    private static final Duration TIMEOUT_SYNC_RUN = Duration.ofMinutes(5);

    @Resource
    private AlgorithmEndpointRegistry endpointRegistry;
    @Resource
    private AlgorithmHttpClient algorithmHttpClient;

    @Override
    public void assertConfigured() {
        if (endpointRegistry.find(AlgorithmEndpointRegistry.GEO_CONTENT).isEmpty()) {
            throw exception(URL_IMPORT_ALGORITHM_NOT_CONFIGURED);
        }
    }

    @Override
    public JsonNode createJob(CreateJobRequest request, AlgorithmContext context) {
        assertConfigured();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("source_mode", StrUtil.blankToDefault(request.sourceMode(), "url"));
        body.put("url", StrUtil.blankToDefault(request.url(), null));
        body.put("pasted_content", StrUtil.blankToDefault(request.pastedContent(), null));
        body.put("project_name", StrUtil.blankToDefault(request.projectName(), null));
        body.put("source_label", StrUtil.blankToDefault(request.sourceLabel(), null));
        body.put("notes", StrUtil.blankToDefault(request.notes(), null));
        body.put("outputs", request.outputs() == null || request.outputs().isEmpty()
                ? List.of("knowledge", "keywords", "titles") : request.outputs());
        if (StrUtil.isNotBlank(request.language())) {
            body.put("language", request.language().trim());
        }
        body.put("run_async", request.runAsync());
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH,
                body,
                buildHeaders(context),
                request.runAsync() ? TIMEOUT_CREATE : TIMEOUT_SYNC_RUN
        ), "createJob");
    }

    @Override
    public JsonNode getJobStatus(Long algorithmJobId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.get(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmJobId + "/status",
                null,
                buildHeaders(context)
        ), "getJobStatus");
    }

    @Override
    public JsonNode getJob(Long algorithmJobId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.get(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmJobId,
                null,
                buildHeaders(context)
        ), "getJob");
    }

    @Override
    public JsonNode retryJob(Long algorithmJobId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmJobId + "/retry",
                null,
                buildHeaders(context),
                TIMEOUT_SYNC_RUN
        ), "retryJob");
    }

    @Override
    public JsonNode runJob(Long algorithmJobId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmJobId + "/run",
                null,
                buildHeaders(context),
                TIMEOUT_SYNC_RUN
        ), "runJob");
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
            String detail = StrUtil.nullToEmpty(ex.getMessage());
            log.warn("[HttpGeoUrlImportAlgorithmClient][{}] HTTP {} detail={}",
                    action, ex.getStatusCode(), detail);
            if (ex.getStatusCode() == 422 && isUrlRejected(detail)) {
                throw exception(URL_IMPORT_INVALID_URL);
            }
            throw exception(URL_IMPORT_ALGORITHM_CALL_FAILED);
        }
    }

    private static boolean isUrlRejected(String detail) {
        String lower = detail.toLowerCase(Locale.ROOT);
        return lower.contains("ssrf") || lower.contains("url")
                || detail.contains("网址") || detail.contains("内网") || detail.contains("私有");
    }

}
