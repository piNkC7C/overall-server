package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 知识库刷新切片结果 Response VO")
@Data
public class GeoKnowledgeBaseRefreshRespVO {

    @Schema(description = "切片总数")
    private Integer chunkCount;

    @Schema(description = "已真实向量化切片数")
    private Integer vectorizedCount;

    @Schema(description = "向量服务商")
    private String embeddingProvider;

    @Schema(description = "向量模型")
    private String embeddingModel;

}
