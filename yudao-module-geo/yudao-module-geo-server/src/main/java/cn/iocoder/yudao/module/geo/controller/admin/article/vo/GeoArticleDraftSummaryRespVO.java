package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 草稿池汇总 Response VO")
@Data
public class GeoArticleDraftSummaryRespVO {

    @Schema(description = "草稿总数")
    private Long total;
    @Schema(description = "未发布数")
    private Long unpublishedCount;
    @Schema(description = "已发布数")
    private Long publishedCount;
    @Schema(description = "今日新增")
    private Long todayCreated;

}
