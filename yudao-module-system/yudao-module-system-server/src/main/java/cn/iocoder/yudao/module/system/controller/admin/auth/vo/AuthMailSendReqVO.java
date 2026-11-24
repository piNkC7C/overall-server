package cn.iocoder.yudao.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 发送邮箱验证码 Request VO")
@Data
public class AuthMailSendReqVO {
    @NotBlank @Email
    private String email;
    @NotNull
    private Integer scene;
}
