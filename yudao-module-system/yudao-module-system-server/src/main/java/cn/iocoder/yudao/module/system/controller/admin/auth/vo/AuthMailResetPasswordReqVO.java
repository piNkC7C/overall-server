package cn.iocoder.yudao.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Schema(description = "管理后台 - 邮箱重置密码 Request VO")
@Data
public class AuthMailResetPasswordReqVO {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String code;
    @NotEmpty
    @Length(min = 4, max = 16)
    private String password;
}
