package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 恢复文章修订 Request VO")
@Data
public class GeoArticleRestoreRevisionReqVO {

    @Schema(description = "文章编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "文章编号不能为空")
    private Long articleId;

    @Schema(description = "修订编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "修订编号不能为空")
    private Long revisionId;

}
