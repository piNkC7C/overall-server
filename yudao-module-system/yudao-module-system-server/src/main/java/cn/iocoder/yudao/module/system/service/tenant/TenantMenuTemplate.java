package cn.iocoder.yudao.module.system.service.tenant;

import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 客户租户内置角色菜单。
 *
 * <p>Standard 套餐 {@code menu_ids} = 客户租户全量菜单 = {@code tenant_admin} 菜单。
 * 其余角色以超级租户 Overall（id=1）同职责角色的菜单为模板，再与套餐取交集
 * （Overall 的 Admin 可能含审计日志/站内信模板管理等不在套餐内的项，须裁掉）。
 *
 * <p>Overall 角色 code 对照：{@code admin} / {@code user} / {@code crm_admin} / {@code crm_user}
 * （客户租户 User 角色 code 为 {@code standard_user}，模板读 Overall 的 {@code user}）。
 */
public final class TenantMenuTemplate {

    public static final long STANDARD_PACKAGE_ID = 100L;
    /** 菜单模板所在超级租户 */
    public static final long TEMPLATE_TENANT_ID = 1L;

    private TenantMenuTemplate() {}

    /**
     * @return Overall 上对应角色的 code；{@code null} 表示用套餐全量（tenant_admin）
     */
    public static String overallTemplateRoleCode(RoleCodeEnum role) {
        if (role == null) {
            return null;
        }
        return switch (role) {
            case TENANT_ADMIN -> null;
            case ADMIN -> RoleCodeEnum.ADMIN.getCode();
            case STANDARD_USER -> "user"; // Overall 展示名 User，code=user
            case CRM_ADMIN -> RoleCodeEnum.CRM_ADMIN.getCode();
            case CRM_USER -> RoleCodeEnum.CRM_USER.getCode();
            default -> null;
        };
    }

    /**
     * @param packageMenuIds       Standard 套餐 menu_ids
     * @param overallTemplateMenus Overall 对应角色的菜单；tenant_admin 传 {@code null}
     */
    public static Set<Long> menusForRole(RoleCodeEnum role, Set<Long> packageMenuIds,
                                         Set<Long> overallTemplateMenus) {
        if (packageMenuIds == null || packageMenuIds.isEmpty()) {
            return Collections.emptySet();
        }
        if (role == RoleCodeEnum.TENANT_ADMIN || overallTemplateMenus == null) {
            return new HashSet<>(packageMenuIds);
        }
        Set<Long> menus = new HashSet<>(overallTemplateMenus);
        menus.retainAll(packageMenuIds);
        return menus;
    }
}
