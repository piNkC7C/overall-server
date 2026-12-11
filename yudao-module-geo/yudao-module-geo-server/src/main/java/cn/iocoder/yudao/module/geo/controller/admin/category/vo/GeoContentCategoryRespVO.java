package cn.iocoder.yudao.module.geo.controller.admin.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 内容分类 Response VO")
@Data
public class GeoContentCategoryRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "分类名称")
    private String name;
    @Schema(description = "Slug 标识")
    private String slug;
    @Schema(description = "分类描述")
    private String description;
    @Schema(description = "排序")
    private Integer sortOrder;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
