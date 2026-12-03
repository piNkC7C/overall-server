package cn.iocoder.yudao.module.system.controller.admin.user.vo.profile;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - 个人中心发送换绑邮箱验证码 Request VO")
@Data
public class UserProfileSendEmailCodeReqVO {

    @Schema(description = "新邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "new@example.com")
    @NotBlank(message = "Email is required.")
    @Email(message = "Email format is invalid.")
    @Size(max = 50, message = "Email length cannot exceed 50 characters.")
    private String email;

}
