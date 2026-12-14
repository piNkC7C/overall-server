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
    @Schema(description = "已生成数（草稿池）")
    private Long generatedCount;
    @Schema(description = "已发布数（内容库 AI 来源）")
    private Long publishedCount;

}
