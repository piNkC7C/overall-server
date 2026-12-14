package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 草稿 Response VO")
@Data
public class GeoArticleDraftRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "来源任务编号")
    private Long taskId;
    @Schema(description = "来源任务名称")
    private String taskName;
    @Schema(description = "来源标题编号")
    private Long titleId;
    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;
    @Schema(description = "署名作者编号")
    private Long authorId;
    @Schema(description = "署名作者姓名")
    private String authorName;
    @Schema(description = "标题")
    private String title;
    @Schema(description = "Slug")
    private String slug;
    @Schema(description = "摘要")
    private String excerpt;
    @Schema(description = "正文")
    private String content;
    @Schema(description = "SEO 关键词")
    private String keywords;
    @Schema(description = "SEO 描述")
    private String metaDescription;
    @Schema(description = "封面图 URL")
    private String coverImage;
    @Schema(description = "语言")
    private String language;
    @Schema(description = "已发布到内容库的文章编号")
    private Long libraryArticleId;
    @Schema(description = "内容库文章是否仍存在且未进回收站；false 时前端按首次发布处理")
    private Boolean libraryArticleExists;
    @Schema(description = "最近发布修订编号")
    private Long publishedRevisionId;
    @Schema(description = "是否已发布到内容库")
    private Boolean published;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
