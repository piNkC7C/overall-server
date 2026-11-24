package cn.iocoder.yudao.module.system.service.tenant;

import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantPackageDO;

public interface TenantBootstrapService {
    /** 在当前租户上下文中执行；返回租户管理员用户 id */
    Long bootstrap(TenantPackageDO tenantPackage, TenantSaveReqVO createReqVO);
}
