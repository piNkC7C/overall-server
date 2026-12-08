package cn.iocoder.yudao.module.geo.dal.dataobject.aimodel;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO AI 模型。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_ai_model")
@KeySequence("geo_ai_model_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoAiModelDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 名称 */
    private String name;
    /** 模型 ID */
    private String modelId;
    /** chat/embedding */
    private String modelType;
    /** API 地址 */
    private String apiUrl;
    /** API Key */
    private String apiKey;
    /** 故障转移优先级 */
    private Integer failoverPriority;
    /** 最大 tokens */
    private Integer maxTokens;
    /** active/inactive */
    private String status;

}
