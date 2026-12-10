package cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GEO 资料整理原始资料。租户共享。 */
@TableName("geo_enterprise_knowledge_source")
@KeySequence("geo_enterprise_knowledge_source_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoEnterpriseKnowledgeSourceDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long projectId;
    private String originalName;
    private String fileType;
    private Integer characterCount;
    private String content;

}
