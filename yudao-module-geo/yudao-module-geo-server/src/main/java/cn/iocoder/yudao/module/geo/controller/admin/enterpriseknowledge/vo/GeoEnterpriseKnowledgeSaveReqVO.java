package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 企业知识新增/修改 Request VO")
@Data
public class GeoEnterpriseKnowledgeSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "名称不能为空")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "draft/published")
    private String status;
    @Schema(description = "草稿内容")
    private String draftContent;
    @Schema(description = "已发布知识库")
    private Long publishedKnowledgeBaseId;
    @Schema(description = "AI 模型")
    private Long aiModelId;
    @Schema(description = "错误信息")
    private String errorMessage;

}
