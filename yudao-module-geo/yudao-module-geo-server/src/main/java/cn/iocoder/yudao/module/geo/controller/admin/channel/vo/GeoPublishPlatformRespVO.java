package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内置发布平台 Response VO")
@Data
public class GeoPublishPlatformRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "92001")
    private Long id;

    @Schema(description = "平台编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "linkedin")
    private String code;

    @Schema(description = "英文名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "LinkedIn")
    private String name;

    @Schema(description = "中文名称", example = "领英")
    private String nameZh;

    @Schema(description = "Logo 路径", example = "/geo/platforms/linkedin.svg")
    private String logoUrl;

    @Schema(description = "官方站点 URL", example = "https://www.linkedin.com/")
    private String platformUrl;

    @Schema(description = "是否可配置账号", example = "true")
    private Boolean accountConfigurable;

    @Schema(description = "排序", example = "10")
    private Integer sort;

    @Schema(description = "状态", example = "active")
    private String status;

}
