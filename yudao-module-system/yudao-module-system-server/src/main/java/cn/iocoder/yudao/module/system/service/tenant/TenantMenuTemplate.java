package cn.iocoder.yudao.module.system.service.tenant;

import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** 客户租户内置角色菜单：相对套餐 menuIds。第一版五角色均给套餐全量。 */
public final class TenantMenuTemplate {

    public static final long STANDARD_PACKAGE_ID = 100L;

    private TenantMenuTemplate() {}

    public static Set<Long> menusForRole(RoleCodeEnum role, Set<Long> packageMenuIds) {
        if (packageMenuIds == null || packageMenuIds.isEmpty()) {
            return Collections.emptySet();
        }
        return new HashSet<>(packageMenuIds);
    }
}
