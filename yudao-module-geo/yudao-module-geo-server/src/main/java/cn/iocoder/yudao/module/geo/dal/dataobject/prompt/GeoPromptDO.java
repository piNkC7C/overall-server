package cn.iocoder.yudao.module.geo.dal.dataobject.prompt;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 提示词。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_prompt")
@KeySequence("geo_prompt_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoPromptDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 名称 */
    private String name;
    /** 描述（50字以内） */
    private String description;
    /** 场景 */
    private String scene;
    /** 内容 */
    private String content;
    /** 状态 */
    private String status;

}
