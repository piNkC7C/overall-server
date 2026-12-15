package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "手动创建发布任务")
@Data
public class GeoPublishJobCreateReqVO {

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "三月社媒分发")
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 128)
    private String name;

    @Schema(description = "文章编号列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private List<Long> articleIds = new ArrayList<>();

    @Schema(description = "发布源列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private List<GeoPublishTargetVO> targets = new ArrayList<>();
}
