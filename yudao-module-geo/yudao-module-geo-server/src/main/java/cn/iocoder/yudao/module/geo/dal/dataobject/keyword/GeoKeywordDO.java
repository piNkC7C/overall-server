package cn.iocoder.yudao.module.geo.dal.dataobject.keyword;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 关键词。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_keyword")
@KeySequence("geo_keyword_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoKeywordDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 库编号 */
    private Long libraryId;
    /** 关键词 */
    private String name;

}
