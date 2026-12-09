package cn.iocoder.yudao.module.geo.dal.dataobject.keyword;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 租户自定义项目问题模板。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_question_template")
@KeySequence("geo_question_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoQuestionTemplateDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 模板名称 */
    private String name;
    /** 分类 */
    private String category;
    /** 模板表达式 */
    private String pattern;
    /** 排序 */
    private Integer sortOrder;

}
