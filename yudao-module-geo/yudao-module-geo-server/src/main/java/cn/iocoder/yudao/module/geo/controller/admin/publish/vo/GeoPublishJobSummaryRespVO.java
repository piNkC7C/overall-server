package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "发布任务汇总")
@Data
public class GeoPublishJobSummaryRespVO {
    private Long totalCount;
    private Long runningCount;
    private Long completedCount;
    private Long failedCount;
}
