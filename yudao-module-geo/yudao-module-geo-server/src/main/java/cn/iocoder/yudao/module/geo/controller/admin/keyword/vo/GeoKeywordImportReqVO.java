package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - GEO 关键词批量导入 Request VO")
@Data
public class GeoKeywordImportReqVO {

    @Schema(description = "库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "库编号不能为空")
    private Long libraryId;

    @Schema(description = "按行分隔的关键词文本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "导入内容不能为空")
    private String content;

}
