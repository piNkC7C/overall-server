package cn.iocoder.yudao.module.system.service.tenant;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.dept.DeptSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.singleton;

/**
 * 客户租户开通：五内置角色 + 总部/销售部 + 仅注册管理员用户（邮箱必填，不种其它默认账号）。
 * 角色菜单：tenant_admin = 套餐全量；其余按 Overall 同职责角色 ∩ 套餐。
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
        Map<String, Set<Long>> overallRoleMenus = loadOverallRoleMenuTemplates();
        Map<RoleCodeEnum, Long> roleIds = new EnumMap<>(RoleCodeEnum.class);

        // 1. 五角色
        for (RoleCodeEnum code : new RoleCodeEnum[]{
                RoleCodeEnum.TENANT_ADMIN, RoleCodeEnum.ADMIN, RoleCodeEnum.STANDARD_USER,
                RoleCodeEnum.CRM_ADMIN, RoleCodeEnum.CRM_USER}) {
            RoleSaveReqVO roleReq = new RoleSaveReqVO();
            roleReq.setName(code.getName()).setCode(code.getCode()).setSort(code.ordinal()).setRemark("BUILTIN");
            Long roleId = roleService.createRole(roleReq, RoleTypeEnum.SYSTEM.getType());
            String templateCode = TenantMenuTemplate.overallTemplateRoleCode(code);
            Set<Long> templateMenus = templateCode == null ? null
                    : overallRoleMenus.getOrDefault(templateCode, Collections.emptySet());
            permissionService.assignRoleMenu(roleId,
                    TenantMenuTemplate.menusForRole(code, packageMenus, templateMenus));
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

        // 3. 仅注册管理员（邮箱必填；CSO/Sale-Staff 角色保留，账号由租户自行创建）
        String email = StrUtil.blankToDefault(createReqVO.getEmail(), createReqVO.getUsername() + "@example.com");
        String password = createReqVO.getPassword();
        return createUser(createReqVO.getUsername(), createReqVO.getContactName(),
                email, createReqVO.getContactMobile(), password, hqId, roleIds.get(RoleCodeEnum.TENANT_ADMIN));
    }

    /** 读 Overall（tenant_id=1）各模板角色当前菜单。 */
    private Map<String, Set<Long>> loadOverallRoleMenuTemplates() {
        return TenantUtils.execute(TenantMenuTemplate.TEMPLATE_TENANT_ID, () -> {
            Map<String, Set<Long>> map = new HashMap<>();
            List<RoleDO> roles = roleService.getRoleList();
            for (RoleDO role : roles) {
                String code = role.getCode();
                if ("admin".equals(code) || "user".equals(code)
                        || RoleCodeEnum.CRM_ADMIN.getCode().equals(code)
                        || RoleCodeEnum.CRM_USER.getCode().equals(code)) {
                    map.put(code, permissionService.getRoleMenuListByRoleId(role.getId()));
                }
            }
            return map;
        });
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
}
