package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 草稿保存 Request VO")
@Data
public class GeoArticleDraftSaveReqVO {

    @Schema(description = "编号（更新时必填）")
    private Long id;
    @Schema(description = "来源任务编号")
    private Long taskId;
    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;
    @Schema(description = "署名作者编号")
    private Long authorId;
    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标题不能为空")
    private String title;
    @Schema(description = "Slug")
    private String slug;
    @Schema(description = "摘要")
    private String excerpt;
    @Schema(description = "正文", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "正文不能为空")
    private String content;
    @Schema(description = "SEO 关键词")
    private String keywords;
    @Schema(description = "SEO 描述")
    private String metaDescription;
    @Schema(description = "封面图 URL")
    private String coverImage;
    @Schema(description = "是否写入修改记录（仅「立即保存」为 true；信息保存/发布前落库为 false）")
    private Boolean recordRevision;
    @Schema(description = "修改记录标题（类 git commit message；recordRevision=true 时使用，最多 80 字）")
    @Size(max = 80, message = "修改记录标题不能超过 80 字")
    private String revisionSummary;

}
