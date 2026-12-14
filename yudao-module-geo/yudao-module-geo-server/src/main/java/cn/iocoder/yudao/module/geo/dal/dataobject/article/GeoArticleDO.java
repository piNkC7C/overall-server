package cn.iocoder.yudao.module.geo.dal.dataobject.article;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * GEO 内容库文章。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_article")
@KeySequence("geo_article_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoArticleDO extends TenantBaseDO {

    /** 从草稿池发布 */
    public static final String ORIGIN_AI = "ai";
    /** 内容库手动创建 */
    public static final String ORIGIN_MANUAL = "manual";
    /** @deprecated 历史值，迁移后统一为 ai */
    public static final String ORIGIN_TASK = "task";

    public static final String STATUS_DRAFT = "draft";
    public static final String STATUS_PUBLISHED = "published";

    /** @deprecated 内容库不再使用审核态；保留字段兼容历史数据 */
    public static final String REVIEW_PENDING = "pending";
    /** @deprecated 内容库不再使用审核态 */
    public static final String REVIEW_APPROVED = "approved";
    /** @deprecated 内容库不再使用审核态 */
    public static final String REVIEW_REJECTED = "rejected";

    @TableId
    private Long id;
    /** 来源生产任务编号 */
    private Long taskId;
    /** 来源草稿编号 */
    private Long draftId;
    /** 发布时对应的草稿修订编号 */
    private Long publishedRevisionId;
    /** 来源标题编号 */
    private Long titleId;
    /** 关联 AI 监测项目编号 */
    private Long aimonitorProjectId;
    /** 署名作者编号 */
    private Long authorId;
    /** 文章标题 */
    private String title;
    /** Slug 标识 */
    private String slug;
    /** 文章摘要 */
    private String excerpt;
    /** Markdown 正文 */
    private String content;
    /** SEO 关键词（逗号分隔） */
    private String keywords;
    /** SEO 描述 */
    private String metaDescription;
    /** 封面/首图 URL */
    private String coverImage;
    /** 文章语言 */
    private String language;
    /** 来源类型：ai / manual */
    private String contentOrigin;
    /** 发布状态：draft / published */
    private String status;
    /** 审核状态：pending / approved / rejected */
    private String reviewStatus;
    /** 审核意见 */
    private String reviewNote;
    /** 审核人 */
    private String reviewedBy;
    /** 审核时间 */
    private LocalDateTime reviewedTime;
    /** 发布时间 */
    private LocalDateTime publishedTime;
    /** 是否在回收站 */
    private Boolean trashed;
    /** 移入回收站时间 */
    private LocalDateTime trashedTime;

}
