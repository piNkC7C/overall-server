package cn.iocoder.yudao.module.geo.dal.dataobject.image;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 图片库。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_image_library")
@KeySequence("geo_image_library_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoImageLibraryDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 图片数 */
    private Integer imageCount;

}
