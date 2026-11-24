package cn.iocoder.yudao.module.bpm.framework.tenant;

import cn.iocoder.yudao.module.bpm.framework.flowable.config.CrmBpmModelInitializer;
import cn.iocoder.yudao.module.system.api.tenant.TenantCreatedEvent;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class BpmTenantBootstrapListener {

    @Resource
    private CrmBpmModelInitializer crmBpmModelInitializer;

    @EventListener
    public void onTenantCreated(TenantCreatedEvent event) {
        try {
            crmBpmModelInitializer.seedForTenant(event.getTenantId());
        } catch (Exception ex) {
            log.warn("[BpmTenantBootstrap] tenantId={} failed: {}", event.getTenantId(), ex.getMessage());
        }
    }
}
