package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "发布任务分页")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoPublishJobPageReqVO extends PageParam {

    @Schema(description = "状态")
    private String status;

    @Schema(description = "触发方式")
    private String triggerType;

    @Schema(description = "文章编号（筛含该文章的任务）")
    private Long articleId;

    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "创建时间")
    private LocalDateTime[] createTime;
}
