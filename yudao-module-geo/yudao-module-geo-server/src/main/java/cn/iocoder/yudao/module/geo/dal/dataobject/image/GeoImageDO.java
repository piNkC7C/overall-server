package cn.iocoder.yudao.module.geo.dal.dataobject.image;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 图片。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_image")
@KeySequence("geo_image_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoImageDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 库编号 */
    private Long libraryId;
    /** 名称 */
    private String name;
    /** URL */
    private String url;
    /** MIME */
    private String mimeType;
    /** 大小 */
    private Long fileSize;
    /** 宽度（px） */
    private Integer width;
    /** 高度（px） */
    private Integer height;

}
