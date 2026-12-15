package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "创建社媒账号（最小壳）")
@Data
public class GeoSocialAccountSaveReqVO {

    @NotBlank
    @Schema(description = "平台编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String platformCode;

    @NotBlank
    @Schema(description = "展示名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
}
