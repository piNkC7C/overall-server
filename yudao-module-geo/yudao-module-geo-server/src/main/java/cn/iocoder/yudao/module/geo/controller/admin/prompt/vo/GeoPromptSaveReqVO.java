package cn.iocoder.yudao.module.geo.controller.admin.prompt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 提示词新增/修改 Request VO")
@Data
public class GeoPromptSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "名称不能为空")
    private String name;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "状态")
    private String status;

}
