package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 知识库新增/修改 Request VO")
@Data
public class GeoKnowledgeBaseSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "名称不能为空")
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

}
