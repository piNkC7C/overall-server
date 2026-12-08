package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 关键词分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoKeywordPageReqVO extends PageParam {

    @Schema(description = "库编号")
    private Long libraryId;
    @Schema(description = "关键词")
    private String name;

}
