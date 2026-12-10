package cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 资料整理项目。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_enterprise_knowledge")
@KeySequence("geo_enterprise_knowledge_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoEnterpriseKnowledgeDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 名称 */
    private String name;
    /** 描述 */
    private String description;
    /** draft/queued/processing/reviewing/published/failed */
    private String status;
    /** 草稿内容 */
    private String draftContent;
    /** fz-content 算法项目编号 */
    private Long algorithmProjectId;
    /** 结构化生成进度 JSON */
    private String structuredJson;
    /** 合规校验结果 JSON */
    private String validationJson;
    /** 原始资料份数 */
    private Integer sourcesCount;
    /** 修订版本数 */
    private Integer revisionsCount;
    /** 已发布知识库 */
    private Long publishedKnowledgeBaseId;
    /** AI 模型 */
    private Long aiModelId;
    /** 错误信息 */
    private String errorMessage;

}
