package cn.iocoder.yudao.module.system.enums.permission;

import cn.iocoder.yudao.framework.common.util.object.ObjectUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色标识枚举
 */
@Getter
@AllArgsConstructor
public enum RoleCodeEnum {

    SUPER_ADMIN("super_admin", "Super Admin"), // 仅系统租户；绕过套餐
    TENANT_ADMIN("tenant_admin", "Super Admin"), // 客户租户顶层
    ADMIN("admin", "Admin"),
    STANDARD_USER("standard_user", "User"),
    CRM_ADMIN("crm_admin", "CSO"),
    CRM_USER("crm_user", "Sale-Staff"),
    ;

    private final String code;
    private final String name;

    public static boolean isSuperAdmin(String code) {
        return ObjectUtils.equalsAny(code, SUPER_ADMIN.getCode());
    }

    /** 客户租户内置角色（SYSTEM，不可改删） */
    public static Set<String> builtinCustomerCodes() {
        return Arrays.stream(values())
                .map(RoleCodeEnum::getCode)
                .filter(c -> !SUPER_ADMIN.getCode().equals(c))
                .collect(Collectors.toSet());
    }

}
