package cn.iocoder.yudao.module.geo.controller.admin.task.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - GEO 内容生产任务分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoTaskPageReqVO extends PageParam {

    @Schema(description = "任务名称")
    private String name;

    @Schema(description = "任务状态：active/paused")
    private String status;

    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;

    @Schema(description = "标题库编号")
    private Long titleLibraryId;

}
