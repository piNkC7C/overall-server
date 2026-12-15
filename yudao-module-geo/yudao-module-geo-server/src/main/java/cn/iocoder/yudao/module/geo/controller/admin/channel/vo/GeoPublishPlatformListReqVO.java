package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内置发布平台列表 Request VO")
@Data
public class GeoPublishPlatformListReqVO {

    @Schema(description = "平台名称", example = "LinkedIn")
    private String name;

    @Schema(description = "是否可配置账号", example = "true")
    private Boolean accountConfigurable;

    @Schema(description = "状态", example = "active")
    private String status;

}
