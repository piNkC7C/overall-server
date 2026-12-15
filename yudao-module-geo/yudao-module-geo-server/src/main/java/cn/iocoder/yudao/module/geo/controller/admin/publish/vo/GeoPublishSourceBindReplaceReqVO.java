package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "替换 owner 上的发布源绑定")
@Data
public class GeoPublishSourceBindReplaceReqVO {

    @Schema(description = "owner 类型：task / article", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String ownerType;

    @Schema(description = "owner 编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long ownerId;

    @Schema(description = "发布源列表")
    private List<GeoPublishTargetVO> sources = new ArrayList<>();
}
