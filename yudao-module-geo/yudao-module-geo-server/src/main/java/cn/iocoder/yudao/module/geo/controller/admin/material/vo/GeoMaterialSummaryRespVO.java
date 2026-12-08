package cn.iocoder.yudao.module.geo.controller.admin.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资产概览统计")
@Data
public class GeoMaterialSummaryRespVO {

    @Schema(description = "企业知识项目数")
    private Long enterprise;
    @Schema(description = "知识库数")
    private Long knowledge;
    @Schema(description = "关键词库数")
    private Long keywordLibraries;
    @Schema(description = "关键词总数")
    private Long keywords;
    @Schema(description = "标题库数")
    private Long titleLibraries;
    @Schema(description = "标题总数")
    private Long titles;
    @Schema(description = "图片库数")
    private Long imageLibraries;
    @Schema(description = "图片总数")
    private Long images;
    @Schema(description = "作者数")
    private Long authors;
    @Schema(description = "AI 模型数")
    private Long aiModels;
    @Schema(description = "提示词数")
    private Long prompts;
    @Schema(description = "知识切片数")
    private Long knowledgeChunks;
    @Schema(description = "已向量化切片数")
    private Long vectorizedChunks;
    @Schema(description = "未向量化切片数")
    private Long unvectorizedChunks;
    @Schema(description = "启用中的 embedding 模型数")
    private Long activeEmbeddingModels;
    @Schema(description = "默认 embedding 模型名")
    private String defaultEmbeddingModel;
    @Schema(description = "切片策略")
    private String chunkStrategy;
    @Schema(description = "知识最近更新时间")
    private String latestKnowledgeUpdatedAt;
    @Schema(description = "元数据就绪知识库数")
    private Long metadataReadyCount;
    @Schema(description = "已审核知识库数")
    private Long reviewedKnowledgeBases;
    @Schema(description = "高风险待处理数")
    private Long highRiskPendingCount;
    @Schema(description = "知识库容量已用")
    private Long knowledgeQuotaUsed;
    @Schema(description = "知识库容量上限；null 表示不限")
    private Long knowledgeQuotaLimit;
    @Schema(description = "知识健康：ready/needs_vectorization/no_embedding/empty")
    private String knowledgeHealth;

}
