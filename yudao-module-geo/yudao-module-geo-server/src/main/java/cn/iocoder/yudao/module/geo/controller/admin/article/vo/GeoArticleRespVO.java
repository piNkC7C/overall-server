package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 内容库文章 Response VO")
@Data
public class GeoArticleRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "来源生产任务编号")
    private Long taskId;
    @Schema(description = "来源生产任务名称")
    private String taskName;
    @Schema(description = "来源草稿编号")
    private Long draftId;
    @Schema(description = "发布时对应的草稿修订编号")
    private Long publishedRevisionId;
    @Schema(description = "来源标题编号")
    private Long titleId;
    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;
    @Schema(description = "署名作者编号")
    private Long authorId;
    @Schema(description = "署名作者姓名")
    private String authorName;
    @Schema(description = "文章标题")
    private String title;
    @Schema(description = "Slug 标识")
    private String slug;
    @Schema(description = "文章摘要")
    private String excerpt;
    @Schema(description = "Markdown 正文")
    private String content;
    @Schema(description = "SEO 关键词")
    private String keywords;
    @Schema(description = "SEO 描述")
    private String metaDescription;
    @Schema(description = "封面/首图 URL")
    private String coverImage;
    @Schema(description = "文章语言")
    private String language;
    @Schema(description = "来源类型：ai/manual")
    private String contentOrigin;
    @Schema(description = "发布状态：draft/published")
    private String status;
    @Schema(description = "审核状态：pending/approved/rejected")
    private String reviewStatus;
    @Schema(description = "审核意见")
    private String reviewNote;
    @Schema(description = "审核人")
    private String reviewedBy;
    @Schema(description = "审核时间")
    private LocalDateTime reviewedTime;
    @Schema(description = "发布时间")
    private LocalDateTime publishedTime;
    @Schema(description = "是否在回收站")
    private Boolean trashed;
    @Schema(description = "移入回收站时间")
    private LocalDateTime trashedTime;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "已配置发布源数量")
    private Integer publishSourceCount;
    @Schema(description = "最近发布任务编号")
    private Long lastPublishJobId;
    @Schema(description = "最近发布任务状态：queued/running/completed/failed")
    private String lastPublishStatus;

}
