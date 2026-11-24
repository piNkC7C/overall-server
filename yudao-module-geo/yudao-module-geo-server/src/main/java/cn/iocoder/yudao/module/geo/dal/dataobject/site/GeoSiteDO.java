package cn.iocoder.yudao.module.geo.dal.dataobject.site;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 站点。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_site")
@KeySequence("geo_site_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoSiteDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 站点名称 */
    private String name;
    /** 主域名（展示用；域名连接分区后续细化） */
    private String primaryDomain;
    /**
     * 状态：draft / online / offline
     */
    private String status;
    /**
     * 投放区域：china / global（对齐 fzgeo delivery_region）
     */
    private String deliveryRegion;
    private String remark;

}
