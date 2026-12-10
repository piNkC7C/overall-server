package cn.iocoder.yudao.module.geo.dal.dataobject.author;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 作者。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_author")
@KeySequence("geo_author_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoAuthorDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 姓名 */
    private String name;
    /** 简介 */
    private String bio;
    /** 邮箱 */
    private String email;
    /** 头像 */
    private String avatar;
    /** 网站 */
    private String website;
    /** 社交链接 */
    private String socialLinks;

}
