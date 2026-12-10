package cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointProperties;
import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointRegistry;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpException;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ENTERPRISE_KNOWLEDGE_ALGORITHM_NOT_CONFIGURED;

/**
 * GEO 资料整理算法 HTTP 客户端（对接 fz-content `/api/v1/enterprise-knowledge`）。
 */
@Component
@Slf4j
public class HttpGeoEnterpriseKnowledgeAlgorithmClient implements GeoEnterpriseKnowledgeAlgorithmClient {

    private static final String BASE_PATH = "/api/v1/enterprise-knowledge";
    private static final Duration TIMEOUT_ASYNC_CREATE = Duration.ofSeconds(60);
    private static final Duration TIMEOUT_SYNC_RUN = Duration.ofMinutes(5);
    private static final Duration TIMEOUT_UPLOAD = Duration.ofSeconds(60);
    private static final Duration TIMEOUT_BINARY = Duration.ofSeconds(30);

    @Resource
    private AlgorithmEndpointRegistry endpointRegistry;
    @Resource
    private AlgorithmHttpClient algorithmHttpClient;

    private final HttpClient multipartClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Override
    public void assertConfigured() {
        if (endpointRegistry.find(AlgorithmEndpointRegistry.GEO_CONTENT).isEmpty()) {
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_NOT_CONFIGURED);
        }
    }

    @Override
    public JsonNode createProject(CreateProjectRequest request, AlgorithmContext context) {
        assertConfigured();
        Map<String, String> fields = new LinkedHashMap<>();
        if (StrUtil.isNotBlank(request.name())) {
            fields.put("name", request.name().trim());
        }
        if (StrUtil.isNotBlank(request.description())) {
            fields.put("description", request.description().trim());
        }
        if (StrUtil.isNotBlank(request.content())) {
            fields.put("content", request.content());
        }
        if (StrUtil.isNotBlank(request.language())) {
            fields.put("language", request.language().trim());
        }
        fields.put("run_async", request.runAsync() ? "true" : "false");
        List<MultipartFilePart> fileParts = request.files() == null ? List.of() : request.files().stream()
                .map(f -> new MultipartFilePart("files", f.filename(), f.contentType(), f.bytes()))
                .toList();
        return postMultipart(BASE_PATH, fields, fileParts, context,
                request.runAsync() ? TIMEOUT_ASYNC_CREATE : TIMEOUT_SYNC_RUN, "createProject");
    }

    @Override
    public JsonNode getProject(Long algorithmProjectId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.get(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmProjectId,
                null,
                buildHeaders(context)
        ), "getProject");
    }

    @Override
    public JsonNode getStatus(Long algorithmProjectId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.get(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmProjectId + "/status",
                null,
                buildHeaders(context)
        ), "getStatus");
    }

    @Override
    public JsonNode autosave(Long algorithmProjectId, String content, AlgorithmContext context) {
        assertConfigured();
        Map<String, Object> body = Map.of("content", content);
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmProjectId + "/autosave",
                body,
                buildHeaders(context)
        ), "autosave");
    }

    @Override
    public JsonNode validateDraft(Long algorithmProjectId, String content, AlgorithmContext context) {
        assertConfigured();
        Map<String, Object> body = Map.of("content", content);
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmProjectId + "/validate",
                body,
                buildHeaders(context)
        ), "validateDraft");
    }

    @Override
    public JsonNode uploadEditorImage(Long algorithmProjectId, UploadedBinary image, String alt, AlgorithmContext context) {
        assertConfigured();
        Map<String, String> fields = new LinkedHashMap<>();
        if (StrUtil.isNotBlank(alt)) {
            fields.put("alt", alt.trim());
        }
        List<MultipartFilePart> fileParts = List.of(
                new MultipartFilePart("image", image.filename(), image.contentType(), image.bytes()));
        return postMultipart(BASE_PATH + "/" + algorithmProjectId + "/editor/images/upload",
                fields, fileParts, context, TIMEOUT_UPLOAD, "uploadEditorImage");
    }

    @Override
    public JsonNode restoreRevision(Long algorithmProjectId, Long revisionId, AlgorithmContext context) {
        assertConfigured();
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmProjectId + "/revisions/" + revisionId + "/restore",
                null,
                buildHeaders(context)
        ), "restoreRevision");
    }

    @Override
    public JsonNode publish(Long algorithmProjectId, String content, AlgorithmContext context) {
        assertConfigured();
        Map<String, Object> body = StrUtil.isNotBlank(content) ? Map.of("content", content) : Map.of();
        return execute(() -> algorithmHttpClient.post(
                AlgorithmEndpointRegistry.GEO_CONTENT,
                BASE_PATH + "/" + algorithmProjectId + "/publish",
                body,
                buildHeaders(context),
                TIMEOUT_SYNC_RUN
        ), "publish");
    }

    @Override
    public void deleteProject(Long algorithmProjectId, AlgorithmContext context) {
        assertConfigured();
        try {
            algorithmHttpClient.exchange(
                    AlgorithmEndpointRegistry.GEO_CONTENT,
                    "DELETE",
                    BASE_PATH + "/" + algorithmProjectId,
                    null,
                    buildHeaders(context)
            );
        } catch (AlgorithmHttpException ex) {
            if (ex.getStatusCode() == 404) {
                log.info("[HttpGeoEnterpriseKnowledgeAlgorithmClient][deleteProject] remote {} already gone (404)",
                        algorithmProjectId);
                return;
            }
            log.warn("[HttpGeoEnterpriseKnowledgeAlgorithmClient][deleteProject] HTTP {} detail={}",
                    ex.getStatusCode(), ex.getMessage());
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
    }

    @Override
    public BinaryPayload fetchUpload(String relativePath) {
        assertConfigured();
        AlgorithmEndpointProperties.Endpoint endpoint = endpointRegistry.require(AlgorithmEndpointRegistry.GEO_CONTENT);
        String cleanPath = StrUtil.removePrefix(StrUtil.trim(relativePath), "/");
        String urlPath = "/uploads/" + cleanPath;
        URI uri = join(endpoint.getBaseUrl(), urlPath);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(TIMEOUT_BINARY)
                    .GET()
                    .build();
            HttpResponse<byte[]> response = multipartClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() >= 400) {
                return null;
            }
            String contentType = response.headers().firstValue("Content-Type").orElse("application/octet-stream");
            return new BinaryPayload(response.body(), contentType);
        } catch (Exception ex) {
            log.warn("[HttpGeoEnterpriseKnowledgeAlgorithmClient][fetchUpload] failed uri={} err={}",
                    uri, ex.getMessage());
            return null;
        }
    }

    private JsonNode postMultipart(String path, Map<String, String> fields,
                                   List<MultipartFilePart> files, AlgorithmContext context,
                                   Duration timeout, String action) {
        AlgorithmEndpointProperties.Endpoint endpoint = endpointRegistry.require(AlgorithmEndpointRegistry.GEO_CONTENT);
        String boundary = "----OverallBoundary" + UUID.randomUUID().toString().replace("-", "");
        byte[] payload = buildMultipartBody(boundary, fields, files);
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(join(endpoint.getBaseUrl(), path))
                    .timeout(timeout)
                    .header("Accept", "application/json")
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary);
            buildHeaders(context).forEach((k, v) -> {
                if (StrUtil.isNotBlank(k) && v != null) {
                    builder.header(k, v);
                }
            });
            builder.POST(HttpRequest.BodyPublishers.ofByteArray(payload));
            HttpResponse<String> response = multipartClient.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String responseBody = response.body();
            if (response.statusCode() >= 400) {
                log.warn("[HttpGeoEnterpriseKnowledgeAlgorithmClient][{}] HTTP {} body={}",
                        action, response.statusCode(), StrUtil.maxLength(responseBody, 400));
                throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
            }
            if (StrUtil.isBlank(responseBody)) {
                return JsonUtils.parseTree("{}");
            }
            return JsonUtils.parseTree(responseBody);
        } catch (RuntimeException ex) {
            if (ex.getClass().getName().contains("ServiceException")) {
                throw ex;
            }
            log.warn("[HttpGeoEnterpriseKnowledgeAlgorithmClient][{}] failed err={}", action, ex.getMessage());
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        } catch (Exception ex) {
            log.warn("[HttpGeoEnterpriseKnowledgeAlgorithmClient][{}] failed err={}", action, ex.getMessage());
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
    }

    private static byte[] buildMultipartBody(String boundary, Map<String, String> fields,
                                             List<MultipartFilePart> files) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            if (fields != null) {
                for (Map.Entry<String, String> entry : fields.entrySet()) {
                    if (entry.getValue() == null) {
                        continue;
                    }
                    out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(("Content-Disposition: form-data; name=\"" + sanitizeQuoted(entry.getKey()) + "\"\r\n\r\n")
                            .getBytes(StandardCharsets.UTF_8));
                    out.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                    out.write("\r\n".getBytes(StandardCharsets.UTF_8));
                }
            }
            if (files != null) {
                for (MultipartFilePart file : files) {
                    String safeName = sanitizeQuoted(StrUtil.blankToDefault(file.filename(), "upload.bin"));
                    String contentType = StrUtil.blankToDefault(file.contentType(), "application/octet-stream");
                    out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(("Content-Disposition: form-data; name=\"" + sanitizeQuoted(file.fieldName())
                            + "\"; filename=\"" + safeName + "\"\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    if (file.bytes() != null) {
                        out.write(file.bytes());
                    }
                    out.write("\r\n".getBytes(StandardCharsets.UTF_8));
                }
            }
            out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to build multipart body", ex);
        }
        return out.toByteArray();
    }

    private static String sanitizeQuoted(String value) {
        return StrUtil.nullToEmpty(value).replace("\"", "_").replace("\r", "").replace("\n", "");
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
            log.warn("[HttpGeoEnterpriseKnowledgeAlgorithmClient][{}] HTTP {} detail={}",
                    action, ex.getStatusCode(), StrUtil.nullToEmpty(ex.getMessage()));
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
    }

    private static URI join(String baseUrl, String path) {
        String base = StrUtil.removeSuffix(baseUrl.trim(), "/");
        String p = path == null ? "" : path.trim();
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return URI.create(base + p);
    }

    private record MultipartFilePart(String fieldName, String filename, String contentType, byte[] bytes) {}

}
