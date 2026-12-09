package cn.iocoder.yudao.module.geo.service.urlimport.algorithm;

import cn.hutool.json.JSONObject;

import java.util.List;

/**
 * GEO AI 采集算法对接口。
 * <p>
 * 算法侧 HTTP 契约待定；现行由 {@link MockGeoUrlImportAlgorithmClient} 返回可预览的假数据。
 * 真实对接时替换实现（或按配置切换），勿在编排层散落 HTTP。
 */
public interface GeoUrlImportAlgorithmClient {

    /**
     * 根据来源文本生成知识 / 关键词 / 标题等解析结果。
     *
     * @param request 采集上下文
     * @return analysis JSON（含 summary、library_name、keywords、titles、knowledge_markdown 等）
     */
    JSONObject analyze(AnalyzeRequest request);

    /** 采集分析请求 */
    record AnalyzeRequest(
            Long jobId,
            String sourceMode,
            String url,
            String sourceDomain,
            String projectName,
            String sourceLabel,
            String sourceText,
            List<String> outputs
    ) {}
}
