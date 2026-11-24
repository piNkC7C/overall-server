package cn.iocoder.yudao.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 邮箱验证码登录 Request VO")
@Data
public class AuthMailLoginReqVO {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String code;
}
