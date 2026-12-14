package cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GEO 资料整理修订历史。租户共享；业务侧本地落库，不依赖算法存储。 */
@TableName("geo_enterprise_knowledge_revision")
@KeySequence("geo_enterprise_knowledge_revision_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoEnterpriseKnowledgeRevisionDO extends TenantBaseDO {

    public static final String SOURCE_AI_GENERATE = "ai_generate";
    public static final String SOURCE_MANUAL = "manual";
    public static final String SOURCE_RESTORE = "restore";
    public static final String SOURCE_PUBLISH = "publish";

    @TableId
    private Long id;
    private Long projectId;
    /** 来源：ai_generate / manual / restore / publish */
    private String source;
    private String summary;
    private String content;
    /** 是否为当前已发布到知识库的版本 */
    private Boolean publishedToLibrary;

}
