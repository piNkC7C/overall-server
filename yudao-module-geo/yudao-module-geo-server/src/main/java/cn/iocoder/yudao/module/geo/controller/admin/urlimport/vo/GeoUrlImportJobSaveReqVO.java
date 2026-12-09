package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO URL 导入创建 Request VO")
@Data
public class GeoUrlImportJobSaveReqVO {

    @Schema(description = "来源模式：url / pasted", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "来源模式不能为空")
    private String sourceMode;

    @Schema(description = "目标 URL")
    private String url;

    @Schema(description = "粘贴正文")
    private String pastedContent;

    @Schema(description = "项目 / 主题")
    private String projectName;

    @Schema(description = "来源标签")
    private String sourceLabel;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "输出类型 knowledge/keywords/titles")
    private List<String> outputs;

    @Schema(description = "目标输出语言（如 en-US / zh-CN），留空跟随当前界面语言")
    private String language;

}
