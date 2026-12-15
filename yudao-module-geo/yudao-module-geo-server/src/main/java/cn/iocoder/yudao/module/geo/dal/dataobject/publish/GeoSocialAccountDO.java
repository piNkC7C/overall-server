package cn.iocoder.yudao.module.geo.dal.dataobject.publish;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 社媒发文账号（最小壳）。租户共享。
 */
@TableName("geo_social_account")
@KeySequence("geo_social_account_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoSocialAccountDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 内置平台 code */
    private String platformCode;
    /** 展示名 */
    private String name;
    /** active / paused */
    private String status;

}
