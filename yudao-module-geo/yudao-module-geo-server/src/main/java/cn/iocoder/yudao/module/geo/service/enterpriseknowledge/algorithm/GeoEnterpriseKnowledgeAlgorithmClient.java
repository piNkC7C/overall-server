package cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm;

import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * GEO 资料整理算法对接口（对接 fz-content `/api/v1/enterprise-knowledge`）。
 */
public interface GeoEnterpriseKnowledgeAlgorithmClient {

    /**
     * 校验 geo-content 算法端点已配置，否则抛出业务异常。
     */
    void assertConfigured();

    /**
     * 创建资料整理项目（POST /api/v1/enterprise-knowledge，multipart/form-data）。
     */
    JsonNode createProject(CreateProjectRequest request, AlgorithmContext context);

    /**
     * 查询项目详情（含原始资料与修订历史）。
     */
    JsonNode getProject(Long algorithmProjectId, AlgorithmContext context);

    /**
     * 查询草稿生成状态。
     */
    JsonNode getStatus(Long algorithmProjectId, AlgorithmContext context);

    /**
     * 自动保存草稿并生成修订记录。
     */
    JsonNode autosave(Long algorithmProjectId, String content, AlgorithmContext context);

    /**
     * 合规与结构校验。
     */
    JsonNode validateDraft(Long algorithmProjectId, String content, AlgorithmContext context);

    /**
     * 上传草稿编辑器插图。
     */
    JsonNode uploadEditorImage(Long algorithmProjectId, UploadedBinary image, String alt, AlgorithmContext context);

    /**
     * 恢复到历史修订版本。
     */
    JsonNode restoreRevision(Long algorithmProjectId, Long revisionId, AlgorithmContext context);

    /**
     * 发布草稿至算法侧知识库。
     */
    JsonNode publish(Long algorithmProjectId, String content, AlgorithmContext context);

    /**
     * 删除算法侧项目。
     */
    void deleteProject(Long algorithmProjectId, AlgorithmContext context);

    /**
     * 读取算法侧静态上传文件字节（用于代理图片预览）。
     */
    BinaryPayload fetchUpload(String relativePath);

    record UploadedBinary(String filename, String contentType, byte[] bytes) {}

    record BinaryPayload(byte[] bytes, String contentType) {}

    record CreateProjectRequest(
            String name,
            String description,
            String content,
            String language,
            boolean runAsync,
            List<UploadedBinary> files
    ) {}

    record AlgorithmContext(
            Long tenantId,
            Long adminId,
            String adminName,
            String contentLanguage
    ) {}

}
