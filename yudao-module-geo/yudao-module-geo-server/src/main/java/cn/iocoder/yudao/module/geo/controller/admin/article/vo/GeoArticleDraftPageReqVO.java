package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - GEO 草稿池分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoArticleDraftPageReqVO extends PageParam {

    @Schema(description = "搜索关键词")
    private String search;
    @Schema(description = "来源任务编号")
    private Long taskId;
    @Schema(description = "署名作者编号")
    private Long authorId;
    @Schema(description = "仅未发布到内容库")
    private Boolean unpublishedOnly;

}
