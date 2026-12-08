package cn.iocoder.yudao.module.geo.controller.admin.title.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 标题新增/修改 Request VO")
@Data
public class GeoTitleSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "库编号", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "库编号不能为空")
    private Long libraryId;
    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "标题不能为空")
    private String title;
    @Schema(description = "是否 AI 生成")
    private Boolean isAiGenerated;

}
