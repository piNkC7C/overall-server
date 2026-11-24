package cn.iocoder.yudao.module.system.dal.dataobject.mail;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("system_mail_code")
@KeySequence("system_mail_code_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class MailCodeDO extends BaseDO {
    private Long id;
    private String email;
    private String code;
    private Integer scene;
    private String createIp;
    private Integer todayIndex;
    private Boolean used;
    private LocalDateTime usedTime;
    private String usedIp;
}
