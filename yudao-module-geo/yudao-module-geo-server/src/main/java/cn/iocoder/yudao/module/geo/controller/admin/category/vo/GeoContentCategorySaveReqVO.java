package cn.iocoder.yudao.module.geo.controller.admin.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内容分类新增/修改 Request VO")
@Data
public class GeoContentCategorySaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 128, message = "分类名称长度不能超过 128")
    private String name;

    @Schema(description = "Slug 标识")
    @Size(max = 160, message = "Slug 长度不能超过 160")
    private String slug;

    @Schema(description = "分类描述")
    @Size(max = 512, message = "描述长度不能超过 512")
    private String description;

    @Schema(description = "排序")
    private Integer sortOrder;

}
