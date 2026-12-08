package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 关键词新增/修改 Request VO")
@Data
public class GeoKeywordSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "库编号", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "库编号不能为空")
    private Long libraryId;
    @Schema(description = "关键词", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "关键词不能为空")
    private String name;

}
