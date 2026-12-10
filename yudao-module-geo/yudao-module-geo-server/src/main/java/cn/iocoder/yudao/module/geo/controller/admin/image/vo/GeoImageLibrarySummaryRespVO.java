package cn.iocoder.yudao.module.geo.controller.admin.image.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 图片库汇总统计 Response VO")
@Data
public class GeoImageLibrarySummaryRespVO {

    @Schema(description = "图片库总数", example = "4")
    private Long totalLibraries;

    @Schema(description = "有效图片总数", example = "36")
    private Long totalImages;

    @Schema(description = "占用存储总字节数", example = "12582912")
    private Long totalSize;

    @Schema(description = "库均图片数", example = "9.0")
    private Double avgImages;

}
