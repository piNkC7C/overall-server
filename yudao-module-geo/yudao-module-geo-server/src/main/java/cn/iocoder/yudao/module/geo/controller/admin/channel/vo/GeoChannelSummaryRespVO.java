package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 发布源汇总 Response VO")
@Data
public class GeoChannelSummaryRespVO {

    @Schema(description = "发布源总数（内置平台 + 自定义）", example = "14")
    private Long totalCount;

    @Schema(description = "社媒平台数（内置 + 自定义 social）", example = "11")
    private Long socialCount;

    @Schema(description = "WordPress 发布源数", example = "2")
    private Long wordpressCount;

    @Schema(description = "三方 API 发布源数", example = "1")
    private Long thirdPartyApiCount;

}
