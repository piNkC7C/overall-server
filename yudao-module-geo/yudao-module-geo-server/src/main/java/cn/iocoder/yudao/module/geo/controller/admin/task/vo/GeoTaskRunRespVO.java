package cn.iocoder.yudao.module.geo.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 内容生产任务运行记录 Response VO")
@Data
public class GeoTaskRunRespVO {

    @Schema(description = "运行编号")
    private Long id;
    @Schema(description = "任务编号")
    private Long taskId;
    @Schema(description = "状态：running/completed/failed")
    private String status;
    @Schema(description = "标题编号")
    private Long titleId;
    @Schema(description = "标题文案")
    private String titleText;
    @Schema(description = "生成文章编号")
    private Long articleId;
    @Schema(description = "耗时（毫秒）")
    private Long durationMs;
    @Schema(description = "错误信息")
    private String errorMessage;
    @Schema(description = "开始时间")
    private LocalDateTime startedAt;
    @Schema(description = "结束时间")
    private LocalDateTime finishedAt;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
