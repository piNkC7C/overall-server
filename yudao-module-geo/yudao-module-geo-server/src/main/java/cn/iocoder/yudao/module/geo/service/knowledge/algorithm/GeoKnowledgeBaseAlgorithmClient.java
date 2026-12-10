package cn.iocoder.yudao.module.geo.service.knowledge.algorithm;

import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * GEO 知识库算法对接口（对接 fz-content `/api/v1/knowledge-bases`）。
 */
public interface GeoKnowledgeBaseAlgorithmClient {

    /** 是否已配置算法服务端点 */
    boolean isConfigured();

    /** 手动新建知识库（POST /api/v1/knowledge-bases） */
    JsonNode create(CreateRequest request, AlgorithmContext context);

    /** 上传文件创建知识库（POST /api/v1/knowledge-bases/upload，multipart/form-data） */
    JsonNode upload(UploadRequest request, AlgorithmContext context);

    /** 获取知识库详情与切片预览（GET /api/v1/knowledge-bases/{kb_id}） */
    JsonNode getDetail(Long algorithmKnowledgeBaseId, AlgorithmContext context);

    /** 更新知识库并自动重切片（PUT /api/v1/knowledge-bases/{kb_id}） */
    JsonNode update(Long algorithmKnowledgeBaseId, UpdateRequest request, AlgorithmContext context);

    /** 强制刷新真实向量切片（POST /api/v1/knowledge-bases/{kb_id}/chunks/refresh） */
    JsonNode refreshChunks(Long algorithmKnowledgeBaseId, AlgorithmContext context);

    /** 语义检索召回测试（POST /api/v1/knowledge-bases/{kb_id}/retrieve） */
    JsonNode retrieve(Long algorithmKnowledgeBaseId, String query, int topK, AlgorithmContext context);

    /** 删除知识库（DELETE /api/v1/knowledge-bases/{kb_id}） */
    void delete(Long algorithmKnowledgeBaseId, AlgorithmContext context);

    record AlgorithmContext(Long tenantId, Long adminId, String adminName, String contentLanguage) {}

    record UploadedBinary(String filename, String contentType, byte[] bytes) {}

    record CreateRequest(
            String name,
            String description,
            String content,
            String fileType,
            String importAction
    ) {}

    record UploadRequest(
            String name,
            String description,
            String content,
            String importAction,
            List<UploadedBinary> files
    ) {}

    record UpdateRequest(
            String name,
            String description,
            String content,
            String fileType
    ) {}

}
