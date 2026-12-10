package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 知识库指标汇总 Response VO")
@Data
public class GeoKnowledgeBaseSummaryRespVO {

    @Schema(description = "知识库总数")
    private Long totalKnowledge;

    @Schema(description = "总字数")
    private Long totalWords;

    @Schema(description = "总切片数")
    private Long totalChunks;

    @Schema(description = "待向量化切片数")
    private Long pendingVectors;

}
