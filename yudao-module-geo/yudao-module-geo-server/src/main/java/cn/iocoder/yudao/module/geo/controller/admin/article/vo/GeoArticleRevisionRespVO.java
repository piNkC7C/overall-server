package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 文章修改历史 Response VO")
@Data
public class GeoArticleRevisionRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "草稿编号")
    private Long draftId;
    @Schema(description = "来源：ai_generate/manual/restore（publish 历史数据可能仍存在）")
    private String source;
    @Schema(description = "修订摘要")
    private String summary;
    @Schema(description = "正文快照")
    private String content;
    @Schema(description = "标题快照")
    private String title;
    @Schema(description = "是否已发布到内容库的版本")
    private Boolean publishedToLibrary;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
