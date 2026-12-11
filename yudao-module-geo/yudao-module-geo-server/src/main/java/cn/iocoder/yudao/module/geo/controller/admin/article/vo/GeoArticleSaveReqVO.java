package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 内容库文章新增/修改 Request VO")
@Data
public class GeoArticleSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "来源生产任务编号")
    private Long taskId;

    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;

    @Schema(description = "内容分类编号")
    private Long categoryId;

    @Schema(description = "署名作者编号")
    private Long authorId;

    @Schema(description = "文章标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "文章标题不能为空")
    @Size(max = 255, message = "文章标题长度不能超过 255")
    private String title;

    @Schema(description = "Slug 标识")
    @Size(max = 255)
    private String slug;

    @Schema(description = "文章摘要")
    @Size(max = 1000)
    private String excerpt;

    @Schema(description = "Markdown 正文", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "文章正文不能为空")
    private String content;

    @Schema(description = "SEO 关键词")
    @Size(max = 500)
    private String keywords;

    @Schema(description = "SEO 描述")
    @Size(max = 500)
    private String metaDescription;

    @Schema(description = "封面/首图 URL")
    @Size(max = 1024)
    private String coverImage;

    @Schema(description = "文章语言")
    @Size(max = 20)
    private String language;

}
