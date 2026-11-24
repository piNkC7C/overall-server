package cn.iocoder.yudao.module.crm.framework.tenant;

import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.crm.controller.admin.business.vo.status.CrmBusinessStatusSaveReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.poolconfig.CrmCustomerPoolConfigSaveReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.product.vo.category.CrmProductCategoryCreateReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.product.CrmProductCategoryDO;
import cn.iocoder.yudao.module.crm.service.business.CrmBusinessStatusService;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerPoolConfigService;
import cn.iocoder.yudao.module.crm.service.product.CrmProductCategoryService;
import cn.iocoder.yudao.module.system.api.tenant.TenantCreatedEvent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** 新租户种子：公海配置 + 默认商机状态组 + 薄产品分类 */
@Component
@Slf4j
public class CrmTenantBootstrapListener {

    @Resource
    private CrmCustomerPoolConfigService customerPoolConfigService;
    @Resource
    private CrmBusinessStatusService businessStatusService;
    @Resource
    private CrmProductCategoryService productCategoryService;

    @EventListener
    public void onTenantCreated(TenantCreatedEvent event) {
        TenantUtils.execute(event.getTenantId(), () -> {
            try {
                seedPool();
                seedBusinessStatus();
                seedProductCategory();
            } catch (Exception ex) {
                log.warn("[CrmTenantBootstrap] tenantId={} failed: {}", event.getTenantId(), ex.getMessage());
            }
        });
    }

    private void seedPool() {
        if (customerPoolConfigService.getCustomerPoolConfig() != null) {
            return;
        }
        CrmCustomerPoolConfigSaveReqVO req = new CrmCustomerPoolConfigSaveReqVO();
        req.setEnabled(true);
        req.setContactExpireDays(30);
        req.setDealExpireDays(90);
        req.setNotifyEnabled(true);
        req.setNotifyDays(7);
        customerPoolConfigService.saveCustomerPoolConfig(req);
    }

    private void seedBusinessStatus() {
        CrmBusinessStatusSaveReqVO req = new CrmBusinessStatusSaveReqVO();
        req.setName("Default");
        List<CrmBusinessStatusSaveReqVO.Status> statuses = new ArrayList<>();
        statuses.add(status("Prospecting", "10"));
        statuses.add(status("Qualification", "30"));
        statuses.add(status("Proposal", "60"));
        statuses.add(status("Negotiation", "80"));
        statuses.add(status("Closed Won", "100"));
        req.setStatuses(statuses);
        businessStatusService.createBusinessStatus(req);
    }

    private static CrmBusinessStatusSaveReqVO.Status status(String name, String percent) {
        CrmBusinessStatusSaveReqVO.Status s = new CrmBusinessStatusSaveReqVO.Status();
        s.setName(name);
        s.setPercent(new BigDecimal(percent));
        return s;
    }

    private void seedProductCategory() {
        CrmProductCategoryCreateReqVO req = new CrmProductCategoryCreateReqVO();
        req.setName("General");
        req.setParentId(CrmProductCategoryDO.PARENT_ID_NULL);
        productCategoryService.createProductCategory(req);
    }
}
