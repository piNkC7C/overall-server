package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO AI 采集任务汇总")
@Data
public class GeoUrlImportSummaryRespVO {

    @Schema(description = "任务总数", requiredMode = Schema.RequiredMode.REQUIRED, example = "12")
    private Long total;

    @Schema(description = "已完成", requiredMode = Schema.RequiredMode.REQUIRED, example = "8")
    private Long completed;

    @Schema(description = "处理中（排队中 + 处理中）", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Long running;

    @Schema(description = "需处理（失败）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long failed;

}
