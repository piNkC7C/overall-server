package cn.iocoder.yudao.module.system.service.tenant;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.dept.DeptSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantPackageDO;
import cn.iocoder.yudao.module.system.enums.permission.DataScopeEnum;
import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;
import cn.iocoder.yudao.module.system.enums.permission.RoleTypeEnum;
import cn.iocoder.yudao.module.system.service.dept.DeptService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.singleton;

/**
 * 客户租户开通：五内置角色 + 总部/销售部 + 三角色默认用户
 */
@Service
public class TenantBootstrapServiceImpl implements TenantBootstrapService {

    @Resource
    private RoleService roleService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private DeptService deptService;
    @Resource
    private AdminUserService userService;

    @Override
    public Long bootstrap(TenantPackageDO tenantPackage, TenantSaveReqVO createReqVO) {
        Set<Long> packageMenus = tenantPackage.getMenuIds();
        Map<RoleCodeEnum, Long> roleIds = new EnumMap<>(RoleCodeEnum.class);

        // 1. 五角色
        for (RoleCodeEnum code : new RoleCodeEnum[]{
                RoleCodeEnum.TENANT_ADMIN, RoleCodeEnum.ADMIN, RoleCodeEnum.STANDARD_USER,
                RoleCodeEnum.CRM_ADMIN, RoleCodeEnum.CRM_USER}) {
            RoleSaveReqVO roleReq = new RoleSaveReqVO();
            roleReq.setName(code.getName()).setCode(code.getCode()).setSort(code.ordinal()).setRemark("BUILTIN");
            Long roleId = roleService.createRole(roleReq, RoleTypeEnum.SYSTEM.getType());
            permissionService.assignRoleMenu(roleId, TenantMenuTemplate.menusForRole(code, packageMenus));
            roleIds.put(code, roleId);
        }

        // 2. 部门
        Long hqId = createDept("Headquarters", cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO.PARENT_ID_ROOT, 1);
        Long salesId = createDept("Sales", hqId, 2);

        // data_scope
        permissionService.assignRoleDataScope(roleIds.get(RoleCodeEnum.TENANT_ADMIN),
                DataScopeEnum.ALL.getScope(), Collections.emptySet());
        permissionService.assignRoleDataScope(roleIds.get(RoleCodeEnum.ADMIN),
                DataScopeEnum.ALL.getScope(), Collections.emptySet());
        permissionService.assignRoleDataScope(roleIds.get(RoleCodeEnum.STANDARD_USER),
                DataScopeEnum.SELF.getScope(), Collections.emptySet());
        permissionService.assignRoleDataScope(roleIds.get(RoleCodeEnum.CRM_ADMIN),
                DataScopeEnum.DEPT_AND_CHILD.getScope(), singleton(salesId));
        permissionService.assignRoleDataScope(roleIds.get(RoleCodeEnum.CRM_USER),
                DataScopeEnum.SELF.getScope(), Collections.emptySet());

        // 3. 默认用户
        String email = StrUtil.blankToDefault(createReqVO.getEmail(), createReqVO.getUsername() + "@example.com");
        String password = createReqVO.getPassword();
        Long adminUserId = createUser(createReqVO.getUsername(), createReqVO.getContactName(),
                email, createReqVO.getContactMobile(), password, hqId, roleIds.get(RoleCodeEnum.TENANT_ADMIN));

        String salesLeadUser = uniqueUsername(createReqVO.getUsername(), "cso");
        createUser(salesLeadUser, "Sales Lead", aliasEmail(email, "cso"),
                null, password, salesId, roleIds.get(RoleCodeEnum.CRM_ADMIN));

        String salesUser = uniqueUsername(createReqVO.getUsername(), "sale");
        createUser(salesUser, "Sales Staff", aliasEmail(email, "sale"),
                null, password, salesId, roleIds.get(RoleCodeEnum.CRM_USER));

        return adminUserId;
    }

    private Long createDept(String name, Long parentId, int sort) {
        DeptSaveReqVO dept = new DeptSaveReqVO();
        dept.setName(name);
        dept.setParentId(parentId);
        dept.setSort(sort);
        dept.setStatus(CommonStatusEnum.ENABLE.getStatus());
        return deptService.createDept(dept);
    }

    private Long createUser(String username, String nickname, String email, String mobile,
                            String password, Long deptId, Long roleId) {
        UserSaveReqVO user = new UserSaveReqVO();
        user.setUsername(username);
        user.setNickname(nickname);
        user.setEmail(email);
        user.setMobile(mobile);
        user.setPassword(password);
        user.setDeptId(deptId);
        Long userId = userService.createUser(user);
        permissionService.assignUserRole(userId, singleton(roleId));
        return userId;
    }

    private static String uniqueUsername(String base, String suffix) {
        String cleaned = StrUtil.blankToDefault(base, "user").replaceAll("[^a-zA-Z0-9]", "");
        // 先截断前缀再拼后缀，保证满 30 位的账号也能派生出不同的用户名
        int maxBase = 30 - suffix.length();
        if (cleaned.length() > maxBase) {
            cleaned = cleaned.substring(0, maxBase);
        }
        String raw = cleaned + suffix;
        if (raw.length() < 4) {
            raw = raw + "user";
        }
        return raw;
    }

    private static String aliasEmail(String email, String tag) {
        if (StrUtil.isBlank(email) || !email.contains("@")) {
            return tag + "@example.com";
        }
        int at = email.indexOf('@');
        return email.substring(0, at) + "+" + tag + email.substring(at);
    }
}
