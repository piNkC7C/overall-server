package cn.iocoder.yudao.module.geo.service.urlimport.algorithm;

import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * GEO AI 采集算法对接口（对接 fz-content `/api/v1/url-import`）。
 */
public interface GeoUrlImportAlgorithmClient {

    /**
     * 校验算法端点是否已配置，未配置时抛出业务异常。
     */
    void assertConfigured();

    /**
     * 创建 AI 采集任务（POST /api/v1/url-import）。
     */
    JsonNode createJob(CreateJobRequest request, AlgorithmContext context);

    /**
     * 查询采集任务进度与步骤日志（GET /api/v1/url-import/{job_id}/status）。
     */
    JsonNode getJobStatus(Long algorithmJobId, AlgorithmContext context);

    /**
     * 查询采集任务详情与完整分析结果（GET /api/v1/url-import/{job_id}）。
     */
    JsonNode getJob(Long algorithmJobId, AlgorithmContext context);

    /**
     * 失败任务断点重试（POST /api/v1/url-import/{job_id}/retry）。
     */
    JsonNode retryJob(Long algorithmJobId, AlgorithmContext context);

    /**
     * 立即执行采集任务（POST /api/v1/url-import/{job_id}/run）。
     */
    JsonNode runJob(Long algorithmJobId, AlgorithmContext context);

    /** 算法请求上下文（映射为 X-Tenant-Id / X-Admin-Id / X-Admin-Name / X-Content-Language） */
    record AlgorithmContext(
            Long tenantId,
            Long adminId,
            String adminName,
            String contentLanguage
    ) {}

    /** 创建采集任务请求体 */
    record CreateJobRequest(
            String sourceMode,
            String url,
            String pastedContent,
            String projectName,
            String sourceLabel,
            String notes,
            List<String> outputs,
            String language,
            boolean runAsync
    ) {}

}
