package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内容库汇总 Response VO")
@Data
public class GeoArticleSummaryRespVO {

    @Schema(description = "文章总数（不含回收站）")
    private Long total;
    @Schema(description = "草稿数（待审核）")
    private Long draftCount;
    @Schema(description = "定稿数（审核通过）")
    private Long finalCount;
    @Schema(description = "今日新增数")
    private Long todayCreated;
    @Schema(description = "回收站数量")
    private Long trashedCount;

}
