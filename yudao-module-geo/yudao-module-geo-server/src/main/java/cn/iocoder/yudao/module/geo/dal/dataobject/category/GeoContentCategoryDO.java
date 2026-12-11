package cn.iocoder.yudao.module.geo.dal.dataobject.category;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 内容分类。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_content_category")
@KeySequence("geo_content_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoContentCategoryDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 分类名称 */
    private String name;
    /** Slug 标识 */
    private String slug;
    /** 描述 */
    private String description;
    /** 排序 */
    private Integer sortOrder;

}
