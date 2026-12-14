package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内容库汇总 Response VO")
@Data
public class GeoArticleSummaryRespVO {

    @Schema(description = "文章总数（不含回收站）")
    private Long total;
    @Schema(description = "AI 生成数（从草稿池发布）")
    private Long aiCount;
    @Schema(description = "手动添加数")
    private Long manualCount;
    @Schema(description = "今日新增数")
    private Long todayCreated;
    @Schema(description = "回收站数量")
    private Long trashedCount;

}
