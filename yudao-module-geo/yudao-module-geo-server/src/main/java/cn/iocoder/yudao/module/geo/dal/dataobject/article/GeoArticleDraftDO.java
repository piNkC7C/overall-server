package cn.iocoder.yudao.module.geo.dal.dataobject.article;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * GEO 内容生产草稿。租户共享：同租户有菜单权限者均可读写；不按 creator 裁列表。
 */
@TableName("geo_article_draft")
@KeySequence("geo_article_draft_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoArticleDraftDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long taskId;
    private Long titleId;
    private Long aimonitorProjectId;
    private Long authorId;
    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private String keywords;
    private String metaDescription;
    private String coverImage;
    private String language;
    /** 已发布到内容库的文章编号 */
    private Long libraryArticleId;
    /** 最近一次发布对应的修订编号 */
    private Long publishedRevisionId;

}
