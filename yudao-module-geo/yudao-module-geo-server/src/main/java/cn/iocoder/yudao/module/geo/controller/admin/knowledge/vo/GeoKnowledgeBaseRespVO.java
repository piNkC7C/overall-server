package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 知识库 Response VO")
@Data
public class GeoKnowledgeBaseRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "正文")
    private String content;
    @Schema(description = "来源名")
    private String sourceName;
    @Schema(description = "来源 URL")
    private String sourceUrl;
    @Schema(description = "来源类型")
    private String sourceType;
    @Schema(description = "审核状态")
    private String reviewStatus;
    @Schema(description = "风险等级")
    private String riskLevel;
    @Schema(description = "字符数")
    private Integer characterCount;
    @Schema(description = "词数")
    private Integer wordCount;
    @Schema(description = "切片数")
    private Integer chunkCount;
    @Schema(description = "已向量切片数")
    private Integer vectorizedChunkCount;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
