package cn.iocoder.yudao.module.geo.dal.dataobject.keyword;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 关键词库。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_keyword_library")
@KeySequence("geo_keyword_library_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoKeywordLibraryDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 来源：manual / url_import / pasted_import */
    private String source;
    /** 绑定的 AI 监测项目编号 */
    private Long aimonitorProjectId;
    /** 词条数 */
    private Integer keywordCount;

}
