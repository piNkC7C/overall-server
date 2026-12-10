package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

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

    @Schema(description = "正文", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "正文不能为空")
    private String content;

    @Schema(description = "文档类型：markdown / word / text", example = "markdown")
    private String fileType;

    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;

    @Schema(description = "入库动作：save（仅保存）或 save_and_chunk（保存并切片）", example = "save_and_chunk")
    private String importAction;

}
