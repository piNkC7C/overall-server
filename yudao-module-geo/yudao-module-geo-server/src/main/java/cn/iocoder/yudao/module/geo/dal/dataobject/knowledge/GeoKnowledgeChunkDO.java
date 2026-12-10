package cn.iocoder.yudao.module.geo.dal.dataobject.knowledge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GEO 知识切片。租户共享。 */
@TableName("geo_knowledge_chunk")
@KeySequence("geo_knowledge_chunk_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoKnowledgeChunkDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long knowledgeBaseId;
    private Integer chunkIndex;
    private String chunkTitle;
    private String sectionPath;
    private String chunkStrategy;
    private Integer tokenCount;
    private String content;
    private Long embeddingModelId;
    private Integer embeddingDimensions;
    private String embeddingJson;

}
