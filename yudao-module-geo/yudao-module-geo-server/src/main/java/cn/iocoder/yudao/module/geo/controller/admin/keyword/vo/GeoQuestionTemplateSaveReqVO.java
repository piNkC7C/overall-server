package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 自定义项目问题模板创建/修改 Request VO")
@Data
public class GeoQuestionTemplateSaveReqVO {

    @Schema(description = "模板编号（修改时必填）")
    private Long id;

    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 100, message = "模板名称不能超过 100 个字符")
    private String name;

    @Schema(description = "分类")
    @Size(max = 32, message = "分类不能超过 32 个字符")
    private String category;

    @Schema(description = "模板表达式（如：{关键词}怎么选？）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板表达式不能为空")
    @Size(max = 500, message = "模板表达式不能超过 500 个字符")
    private String pattern;

}
