package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 关键词库指标汇总 Response VO")
@Data
public class GeoKeywordLibrarySummaryRespVO {

    @Schema(description = "库总数")
    private Long totalLibraries;

    @Schema(description = "关键词总数")
    private Long totalKeywords;

    @Schema(description = "已绑定 GEO 项目库数")
    private Long linkedProjectCount;

    @Schema(description = "库均词量")
    private Double avgKeywords;

}
