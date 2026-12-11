package cn.iocoder.yudao.module.geo.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内容生产任务汇总 Response VO")
@Data
public class GeoTaskSummaryRespVO {

    @Schema(description = "任务总数")
    private Long totalTasks;
    @Schema(description = "生产中任务数")
    private Long activeTasks;
    @Schema(description = "草稿数（待审核）")
    private Long draftCount;
    @Schema(description = "定稿数（审核通过）")
    private Long finalCount;

}
