package cn.iocoder.yudao.module.system.api.tenant;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/** 客户租户创建完成事件（监听方自行 TenantUtils.execute） */
@Getter
public class TenantCreatedEvent extends ApplicationEvent {

    private final Long tenantId;
    private final Long contactUserId;

    public TenantCreatedEvent(Object source, Long tenantId, Long contactUserId) {
        super(source);
        this.tenantId = tenantId;
        this.contactUserId = contactUserId;
    }
}
