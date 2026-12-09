package cn.iocoder.yudao.module.geo.dal.dataobject.keyword;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 项目问题组合词组。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_question_phrase")
@KeySequence("geo_question_phrase_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoQuestionPhraseDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 词组分类：region / audience / comparison / industry / reputation / scenario / brand / product / attribute */
    private String type;
    /** 词组内容 */
    private String value;
    /** 排序 */
    private Integer sortOrder;

}
