package cn.iocoder.yudao.module.geo.dal.dataobject.publish;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产任务 / 内容库文章上的发布源绑定。租户共享。
 */
@TableName("geo_publish_source_bind")
@KeySequence("geo_publish_source_bind_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoPublishSourceBindDO extends TenantBaseDO {

    public static final String OWNER_TASK = "task";
    public static final String OWNER_ARTICLE = "article";

    public static final String TYPE_SOCIAL = "social";
    public static final String TYPE_WORDPRESS = "wordpress";
    public static final String TYPE_THIRD_PARTY_API = "third_party_api";
    public static final String TYPE_SITE = "site";

    @TableId
    private Long id;
    /** task / article */
    private String ownerType;
    private Long ownerId;
    /** social / wordpress / third_party_api / site */
    private String targetType;
    private String platformCode;
    private Long socialAccountId;
    private Long channelId;
    private Long siteId;
    private Integer sort;

}
