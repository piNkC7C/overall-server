package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 文章微信富文本导出 Response VO")
@Data
public class GeoArticleWechatHtmlRespVO {

    @Schema(description = "富文本 HTML")
    private String html;

    @Schema(description = "纯文本")
    private String plain;

}
