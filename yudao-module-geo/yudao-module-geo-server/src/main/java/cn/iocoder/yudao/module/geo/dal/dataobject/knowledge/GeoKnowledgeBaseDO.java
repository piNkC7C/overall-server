package cn.iocoder.yudao.module.geo.dal.dataobject.knowledge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 知识库。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_knowledge_base")
@KeySequence("geo_knowledge_base_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoKnowledgeBaseDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 正文 */
    private String content;
    /** 来源名 */
    private String sourceName;
    /** 来源 URL */
    private String sourceUrl;
    /** 来源类型 */
    private String sourceType;
    /** 审核状态 */
    private String reviewStatus;
    /** 风险等级 */
    private String riskLevel;
    /** 字符数 */
    private Integer characterCount;
    /** 词数 */
    private Integer wordCount;
    /** 切片数 */
    private Integer chunkCount;
    /** 已向量切片数 */
    private Integer vectorizedChunkCount;

}
