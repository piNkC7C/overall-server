package cn.iocoder.yudao.module.geo.controller.admin.author.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 作者汇总统计 Response VO")
@Data
public class GeoAuthorSummaryRespVO {

    @Schema(description = "作者数量", example = "8")
    private Long totalAuthors;

    @Schema(description = "已有内容署名的作者数", example = "0")
    private Long activeAuthors;

    @Schema(description = "未有内容署名的作者数", example = "8")
    private Long inactiveAuthors;

    @Schema(description = "人均文章数", example = "0.0")
    private Double avgArticles;

}
