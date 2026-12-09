package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 关键词库可选项目 Option Response VO")
@Data
public class GeoProjectOptionRespVO {

    @Schema(description = "项目编号")
    private Long id;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "品牌名称")
    private String brandName;

}
