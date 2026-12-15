package cn.iocoder.yudao.module.geo.dal.dataobject.channel;

import cn.iocoder.yudao.framework.mybatis.core.type.EncryptTypeHandler;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 自定义发布源（WordPress / 三方 API）。
 * <p>租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 * <p>后续发布任务以本表 id 作为 channelId 引用。
 */
@TableName(value = "geo_channel", autoResultMap = true)
@KeySequence("geo_channel_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoChannelDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 发布源名称 */
    private String name;
    /** 发布方式：wordpress / third_party_api / social（创建后锁定；social 自定义社媒一律不可配置账号） */
    private String publishMethod;
    /** 目标域名 */
    private String domain;
    /** 连接根 URL */
    private String endpointUrl;
    /** 状态：active / paused */
    private String status;
    /** 说明 */
    private String description;
    /** 非密配置 JSON */
    private String configJson;
    /** 加密凭证（Application Password / API secret） */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String secret;

}
