package cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 企业知识。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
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
    /** draft/published */
    private String status;
    /** 草稿内容 */
    private String draftContent;
    /** 已发布知识库 */
    private Long publishedKnowledgeBaseId;
    /** AI 模型 */
    private Long aiModelId;
    /** 错误信息 */
    private String errorMessage;

}
