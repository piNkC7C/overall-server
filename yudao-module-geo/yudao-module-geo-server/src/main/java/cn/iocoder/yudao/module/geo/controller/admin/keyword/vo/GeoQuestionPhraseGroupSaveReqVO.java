package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 项目问题变量组批量保存 Request VO")
@Data
public class GeoQuestionPhraseGroupSaveReqVO {

    @Schema(description = "原变量名（编辑时可传，用于支持重命名变量组）")
    @Size(max = 32, message = "原变量名不能超过 32 个字符")
    private String oldType;

    @Schema(description = "变量名（组名）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "变量名不能为空")
    @Size(max = 32, message = "变量名不能超过 32 个字符")
    private String type;

    @Schema(description = "变量值列表（用中/英文分号隔开）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "变量值不能为空")
    @Size(max = 2000, message = "变量值总长度不能超过 2000 个字符")
    private String valuesText;

}
