package cn.iocoder.yudao.module.aimonitor.framework.algorithm;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.config.AlgorithmEndpointRegistry;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpException;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.ALGORITHM_CALL_FAILED;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.ALGORITHM_NOT_CONFIGURED;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.ALGORITHM_PREFLIGHT_FAILED;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.ALGORITHM_PRIVATE_NETWORK_URL;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.PROJECT_ALREADY_EXISTS;

/**
 * AI 监测算法 HTTP 客户端（/api/v2）。端点名 monitor。
 * 算法 detail 只用于映射/打日志，不直接拼进对用户文案（保持平台 ErrorCode 双语）。
 *
 * <p>长耗时接口按路径自适应覆盖 {@link AlgorithmHttpClient} 默认超时（约 2 分钟），
 * 与前端 {@code api/aimonitor/project.ts} 保持同档。
 */
@Component
@Slf4j
public class MonitorAlgorithmClient {

    private static final String API_V2 = "/api/v2";

    /** 对应 {@code POST /api/v2/preflight} */
    private static final Duration TIMEOUT_PREFLIGHT = Duration.ofMinutes(10);
    /** 对应 {@code POST /api/v2/projects} */
    private static final Duration TIMEOUT_CREATE_PROJECT = Duration.ofMinutes(5);
    /** 对应 {@code POST /api/v2/projects/{id}/scans} */
    private static final Duration TIMEOUT_START_SCAN = Duration.ofMinutes(3);
    /** 对应 {@code POST …/facts/refresh}、{@code POST …/questions/generate} */
    private static final Duration TIMEOUT_LONG_SYNC = Duration.ofMinutes(5);

    @Resource
    private AlgorithmEndpointRegistry endpointRegistry;
    @Resource
    private AlgorithmHttpClient algorithmHttpClient;

    public void assertConfigured() {
        if (endpointRegistry.find(AlgorithmEndpointRegistry.MONITOR).isEmpty()) {
            throw exception(ALGORITHM_NOT_CONFIGURED);
        }
    }

    public JsonNode preflight(Map<String, Object> body) {
        return call(() -> algorithmHttpClient.post(AlgorithmEndpointRegistry.MONITOR, API_V2 + "/preflight",
                body, null, TIMEOUT_PREFLIGHT), true);
    }

    public JsonNode createProject(Map<String, Object> body) {
        return call(() -> algorithmHttpClient.post(AlgorithmEndpointRegistry.MONITOR, API_V2 + "/projects",
                body, null, TIMEOUT_CREATE_PROJECT));
    }

    public JsonNode patchProject(String algorithmProjectId, Map<String, Object> body) {
        return call(() -> algorithmHttpClient.patch(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId), body));
    }

    public JsonNode getProjectsSummary(Integer limit) {
        Map<String, String> query = new LinkedHashMap<>();
        if (limit != null) {
            query.put("limit", String.valueOf(limit));
        }
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                API_V2 + "/projects/summary", query));
    }

    public JsonNode getOverview(String algorithmProjectId) {
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/overview"));
    }

    public JsonNode listScans(String algorithmProjectId, Integer limit) {
        Map<String, String> query = new LinkedHashMap<>();
        if (limit != null) {
            query.put("limit", String.valueOf(limit));
        }
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/scans", query));
    }

    public JsonNode createScan(String algorithmProjectId, Map<String, Object> body) {
        Map<String, Object> payload = body != null ? body : Map.of();
        return call(() -> algorithmHttpClient.post(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/scans", payload, null, TIMEOUT_START_SCAN));
    }

    public JsonNode getScan(String algorithmProjectId, String scanId) {
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/scans/" + encode(scanId)));
    }

    public JsonNode getReport(String algorithmProjectId, String scanId) {
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/scans/" + encode(scanId) + "/report"));
    }

    public JsonNode getSchedule(String algorithmProjectId) {
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/schedule"));
    }

    public JsonNode putSchedule(String algorithmProjectId, Map<String, Object> body) {
        return call(() -> algorithmHttpClient.put(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/schedule", body));
    }

    public JsonNode listPanels(String algorithmProjectId) {
        return call(() -> algorithmHttpClient.get(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/panels"));
    }

    public JsonNode generateQuestions(String algorithmProjectId, Map<String, Object> body) {
        Map<String, Object> payload = body != null ? body : Map.of();
        return call(() -> algorithmHttpClient.post(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/questions/generate", payload, null, TIMEOUT_LONG_SYNC));
    }

    public JsonNode saveActivePanel(String algorithmProjectId, Map<String, Object> body) {
        return call(() -> algorithmHttpClient.put(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/panels/active", body));
    }

    public JsonNode refreshFacts(String algorithmProjectId) {
        return call(() -> algorithmHttpClient.post(AlgorithmEndpointRegistry.MONITOR,
                projectPath(algorithmProjectId) + "/facts/refresh", Map.of(), null, TIMEOUT_LONG_SYNC));
    }

    private static String projectPath(String algorithmProjectId) {
        return API_V2 + "/projects/" + encode(algorithmProjectId);
    }

    private JsonNode call(Caller caller) {
        return call(caller, false);
    }

    private JsonNode call(Caller caller, boolean preflight) {
        assertConfigured();
        try {
            return caller.call();
        } catch (AlgorithmHttpException ex) {
            throwMapped(ex, preflight);
            return null; // unreachable
        }
    }

    private void throwMapped(AlgorithmHttpException ex, boolean preflight) {
        String detail = StrUtil.blankToDefault(ex.getDetail(), ex.getMessage());
        log.warn("[call][monitor algorithm HTTP {} detail={}]", ex.getStatusCode(), detail);
        ErrorCode mapped = mapDetail(ex.getStatusCode(), detail);
        if (mapped != null) {
            throw exception(mapped);
        }
        throw exception(preflight ? ALGORITHM_PREFLIGHT_FAILED : ALGORITHM_CALL_FAILED);
    }

    /** 将算法侧已知 detail（可能中文）映射为平台双语 ErrorCode；未知则返回 null。 */
    private static ErrorCode mapDetail(int statusCode, String detail) {
        if (StrUtil.isBlank(detail)) {
            return null;
        }
        String text = detail.toLowerCase();
        if (detail.contains("不能访问本地或内网")
                || text.contains("private or local")
                || text.contains("local or private")
                || text.contains("private network")
                || text.contains("ssrf")) {
            return ALGORITHM_PRIVATE_NETWORK_URL;
        }
        if (statusCode == 409 && (detail.contains("已存在")
                || text.contains("already exists")
                || text.contains("already exist"))) {
            return PROJECT_ALREADY_EXISTS;
        }
        return null;
    }

    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
    }

    @FunctionalInterface
    private interface Caller {
        JsonNode call();
    }

}
