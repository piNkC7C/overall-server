package cn.iocoder.yudao.module.geo.controller.admin.prompt.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 提示词分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoPromptPageReqVO extends PageParam {

    @Schema(description = "名称")
    private String name;
    @Schema(description = "场景")
    private String scene;
    @Schema(description = "状态")
    private String status;

}
