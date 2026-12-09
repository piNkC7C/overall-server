package cn.iocoder.yudao.module.geo.dal.dataobject.title;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 标题库。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_title_library")
@KeySequence("geo_title_library_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoTitleLibraryDO extends TenantBaseDO {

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
    /** 标题数 */
    private Integer titleCount;
    /** 关联关键词库 */
    private Long keywordLibraryId;
    /** 是否 AI 生成 */
    private Boolean isAiGenerated;

}
