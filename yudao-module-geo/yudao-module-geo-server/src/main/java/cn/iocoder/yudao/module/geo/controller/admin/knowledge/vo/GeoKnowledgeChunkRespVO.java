package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 知识切片 Response VO")
@Data
public class GeoKnowledgeChunkRespVO {

    @Schema(description = "切片编号")
    private Long id;

    @Schema(description = "切片序号（从 0 开始）")
    private Integer chunkIndex;

    @Schema(description = "切片标题")
    private String chunkTitle;

    @Schema(description = "章节路径")
    private String sectionPath;

    @Schema(description = "切片策略")
    private String chunkStrategy;

    @Schema(description = "切片正文")
    private String content;

    @Schema(description = "切片字符长度")
    private Integer contentLength;

    @Schema(description = "Token 估算数")
    private Integer tokenCount;

    @Schema(description = "向量维度（0 表示降级向量）")
    private Integer embeddingDimensions;

    @Schema(description = "是否已完成真实向量化")
    private Boolean vectorized;

}
