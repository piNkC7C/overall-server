package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 项目问题组合词组创建/修改 Request VO")
@Data
public class GeoQuestionPhraseSaveReqVO {

    @Schema(description = "词组编号（修改时必填）")
    private Long id;

    @Schema(description = "词组分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "词组分类不能为空")
    @Size(max = 32, message = "词组分类不能超过 32 个字符")
    private String type;

    @Schema(description = "词组内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "词组内容不能为空")
    @Size(max = 100, message = "词组内容不能超过 100 个字符")
    private String value;

}
