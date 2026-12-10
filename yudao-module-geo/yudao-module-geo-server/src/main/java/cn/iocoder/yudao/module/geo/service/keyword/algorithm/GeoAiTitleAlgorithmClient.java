package cn.iocoder.yudao.module.geo.service.keyword.algorithm;

import java.util.List;

/**
 * GEO AI 批量生成标题算法对接口（对接 fz-content `/api/v1/keyword-libraries/{library_id}/ai-titles/preview`）。
 */
public interface GeoAiTitleAlgorithmClient {

    void assertConfigured();

    /**
     * 调用算法服务基于关键词预览生成 AI 标题。
     */
    PreviewResult previewAiTitles(PreviewRequest request, AlgorithmContext context);

    record PreviewRequest(
            String libraryName,
            List<String> keywords,
            int titleCount,
            String titleStyle,
            String customPrompt,
            String language
    ) {}

    record AlgorithmContext(
            Long tenantId,
            Long adminId,
            String adminName,
            String contentLanguage
    ) {}

    record PreviewCandidate(
            String text,
            String keyword
    ) {}

    record PreviewResult(
            String language,
            boolean fallbackUsed,
            List<PreviewCandidate> candidates
    ) {}

}
