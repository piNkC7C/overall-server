package cn.iocoder.yudao.module.geo.controller.admin.image.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - GEO 图片批量导入 Request VO")
@Data
public class GeoImageImportReqVO {

    @Schema(description = "库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "库编号不能为空")
    private Long libraryId;

    @Schema(description = "按行导入，格式为 name|url 或仅 url", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "导入内容不能为空")
    private String content;

}
