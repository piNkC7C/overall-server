package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 自定义发布源分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoChannelPageReqVO extends PageParam {

    @Schema(description = "发布源名称", example = "Acme WordPress")
    private String name;

    @Schema(description = "发布方式", example = "wordpress")
    private String publishMethod;

    @Schema(description = "状态", example = "active")
    private String status;

}
