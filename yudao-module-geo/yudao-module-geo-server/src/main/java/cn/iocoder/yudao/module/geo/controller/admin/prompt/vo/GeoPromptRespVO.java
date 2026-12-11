package cn.iocoder.yudao.module.geo.controller.admin.prompt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 提示词 Response VO")
@Data
public class GeoPromptRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "被生产任务引用数量")
    private Long taskCount;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
