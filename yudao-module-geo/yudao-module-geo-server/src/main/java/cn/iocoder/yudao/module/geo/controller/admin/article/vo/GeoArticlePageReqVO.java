package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - GEO 内容库文章分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoArticlePageReqVO extends PageParam {

    @Schema(description = "关键词搜索（标题/关键词/摘要）")
    private String search;

    @Schema(description = "来源生产任务编号")
    private Long taskId;

    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;

    @Schema(description = "内容分类编号")
    private Long categoryId;

    @Schema(description = "署名作者编号")
    private Long authorId;

    @Schema(description = "发布状态：draft/published")
    private String status;

    @Schema(description = "审核状态：pending/approved/rejected")
    private String reviewStatus;

    @Schema(description = "文章语言")
    private String language;

    @Schema(description = "来源类型：task/manual")
    private String contentOrigin;

    @Schema(description = "是否查看回收站")
    private Boolean trashed;

}
