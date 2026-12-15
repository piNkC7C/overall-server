package cn.iocoder.yudao.module.geo.dal.dataobject.channel;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 内置社媒发布平台目录（系统级，无租户）。
 */
@TableName("geo_publish_platform")
@KeySequence("geo_publish_platform_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@TenantIgnore
public class GeoPublishPlatformDO extends BaseDO {

    @TableId
    private Long id;
    /** 平台编码 */
    private String code;
    /** 英文名称 */
    private String name;
    /** 中文名称 */
    private String nameZh;
    /** Logo 路径 */
    private String logoUrl;
    /** 官方站点 URL */
    private String platformUrl;
    /** 是否可配置账号 */
    private Boolean accountConfigurable;
    /** 排序 */
    private Integer sort;
    /** 状态：active / paused */
    private String status;

}
