package cn.iocoder.yudao.module.geo.controller.admin.site.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 站点分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoSitePageReqVO extends PageParam {

    @Schema(description = "站点名称", example = "Acme")
    private String name;

    @Schema(description = "状态", example = "draft")
    private String status;

    @Schema(description = "投放区域", example = "global")
    private String deliveryRegion;

}
