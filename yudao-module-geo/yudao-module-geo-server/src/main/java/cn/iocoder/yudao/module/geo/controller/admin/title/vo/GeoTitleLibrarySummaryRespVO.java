package cn.iocoder.yudao.module.geo.controller.admin.title.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 标题库指标汇总 Response VO")
@Data
public class GeoTitleLibrarySummaryRespVO {

    @Schema(description = "标题库总数")
    private long totalLibraries;

    @Schema(description = "标题总数")
    private long totalTitles;

    @Schema(description = "AI 生成标题总数")
    private long aiTitles;

    @Schema(description = "已绑定 GEO 项目库数")
    private long linkedProjectCount;

}
