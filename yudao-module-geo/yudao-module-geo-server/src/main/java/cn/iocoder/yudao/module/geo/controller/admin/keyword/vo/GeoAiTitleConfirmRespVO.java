package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - GEO AI 生成标题确认入库 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoAiTitleConfirmRespVO {

    @Schema(description = "目标标题库编号")
    private Long titleLibraryId;

    @Schema(description = "实际写入数量")
    private Integer insertedCount;

    @Schema(description = "重复跳过数量")
    private Integer skippedCount;

    @Schema(description = "目标标题库最新总数")
    private Integer totalTitles;

}
