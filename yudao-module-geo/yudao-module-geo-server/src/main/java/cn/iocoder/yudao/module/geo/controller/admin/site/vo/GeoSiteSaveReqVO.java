package cn.iocoder.yudao.module.geo.controller.admin.site.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 站点新增/修改 Request VO")
@Data
public class GeoSiteSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "站点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Acme")
    @NotBlank(message = "站点名称不能为空")
    @Size(max = 128, message = "站点名称长度不能超过 128")
    private String name;

    @Schema(description = "主域名", example = "www.example.com")
    @Size(max = 255, message = "主域名长度不能超过 255")
    private String primaryDomain;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "draft")
    @NotBlank(message = "状态不能为空")
    private String status;

    @Schema(description = "投放区域", requiredMode = Schema.RequiredMode.REQUIRED, example = "global")
    @NotBlank(message = "投放区域不能为空")
    private String deliveryRegion;

    @Schema(description = "备注")
    @Size(max = 512, message = "备注长度不能超过 512")
    private String remark;

}
