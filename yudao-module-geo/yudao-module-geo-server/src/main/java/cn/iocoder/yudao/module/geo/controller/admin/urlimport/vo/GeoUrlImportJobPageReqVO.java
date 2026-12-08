package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO URL 导入分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoUrlImportJobPageReqVO extends PageParam {

    @Schema(description = "项目 / 主题")
    private String projectName;
    @Schema(description = "状态")
    private String status;

}
