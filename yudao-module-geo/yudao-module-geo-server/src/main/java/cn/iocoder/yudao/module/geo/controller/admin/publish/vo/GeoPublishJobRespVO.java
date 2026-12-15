package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "发布任务")
@Data
public class GeoPublishJobRespVO {
    private Long id;
    @Schema(description = "任务名称")
    private String name;
    private String triggerType;
    private String status;
    private String currentStep;
    private Integer progressPercent;
    private String errorMessage;
    private String logsJson;
    private Integer articleCount;
    private Integer targetCount;
    private Integer itemCount;
    private Integer successCount;
    private Integer failedCount;
    private LocalDateTime startedTime;
    private LocalDateTime finishedTime;
    private LocalDateTime createTime;
    private List<GeoPublishJobItemRespVO> items = new ArrayList<>();
}
