package cn.iocoder.yudao.module.geo.controller.admin.author.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 作者新增/修改 Request VO")
@Data
public class GeoAuthorSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "姓名不能为空")
    private String name;
    @Schema(description = "简介")
    private String bio;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "网站")
    private String website;

}
