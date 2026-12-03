package cn.iocoder.yudao.module.system.enums.mail;

import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 邮箱验证码场景（与前端 scene 对齐：21 登录 / 22 注册 / 23 重置 / 24 换绑邮箱） */
@Getter
@AllArgsConstructor
public enum EmailCodeSceneEnum {
    ADMIN_LOGIN(21, "admin-mail-login"),
    ADMIN_REGISTER(22, "admin-mail-register"),
    ADMIN_RESET_PASSWORD(23, "admin-mail-reset-password"),
    ADMIN_UPDATE_EMAIL(24, "admin-mail-update-email");

    private final Integer scene;
    private final String templateCode;

    public static EmailCodeSceneEnum valueOfScene(Integer scene) {
        return ArrayUtil.firstMatch(e -> e.getScene().equals(scene), values());
    }
}
