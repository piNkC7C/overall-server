package cn.iocoder.yudao.module.geo.dal.dataobject.title;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 标题。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_title")
@KeySequence("geo_title_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoTitleDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 库编号 */
    private Long libraryId;
    /** 标题 */
    private String title;
    /** 是否 AI 生成 */
    private Boolean isAiGenerated;

}
