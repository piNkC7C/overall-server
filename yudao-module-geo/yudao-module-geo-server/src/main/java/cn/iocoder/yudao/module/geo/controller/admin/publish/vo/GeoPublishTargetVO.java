package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "发布源目标")
@Data
public class GeoPublishTargetVO {

    @Schema(description = "目标类型：social / wordpress / third_party_api / site", requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetType;

    @Schema(description = "社媒平台编码")
    private String platformCode;

    @Schema(description = "社媒账号编号")
    private Long socialAccountId;

    @Schema(description = "自定义发布源编号")
    private Long channelId;

    @Schema(description = "站点编号")
    private Long siteId;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "展示名（响应）")
    private String label;
}
