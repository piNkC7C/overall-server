package cn.iocoder.yudao.module.geo.service.task.algorithm;

import java.util.List;

/**
 * GEO 内容生产与文章导出算法客户端（对接 fz-content `/api/v1/tasks` 与 `/api/v1/articles`）。
 * <p>仅负责纯 AI 写作与微信富文本转换，任务与文章主数据一律由本系统本地落库。</p>
 */
public interface GeoTaskAlgorithmClient {

    boolean isConfigured();

    void assertConfigured();

    /**
     * 调用算法服务基于单个标题、关联知识库与 Prompt 生成一篇文章初稿。
     */
    GenerateResult generateArticle(GenerateRequest request, AlgorithmContext context);

    /**
     * 调用算法服务将 Markdown 正文转为微信公众号富文本 HTML。
     */
    WechatHtmlResult exportWechatHtml(String markdownContent, AlgorithmContext context);

    record AlgorithmContext(Long tenantId, Long adminId, String adminName, String contentLanguage) {
    }

    record GenerateRequest(
            String taskName,
            String title,
            String keyword,
            List<Long> algorithmKnowledgeBaseIds,
            String promptTemplate,
            String systemPrompt,
            String language
    ) {
    }

    record GenerateResult(
            String title,
            String slug,
            String excerpt,
            String content,
            String keywords,
            String metaDescription,
            String language
    ) {
    }

    record WechatHtmlResult(
            String html,
            String plain
    ) {
    }

}
