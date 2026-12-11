package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO 文章批量操作 Request VO")
@Data
public class GeoArticleBatchReqVO {

    @Schema(description = "文章编号列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请至少选择一篇文章")
    private List<Long> ids;

    @Schema(description = "审核状态（批量审核时使用）：approved/rejected/pending")
    private String reviewStatus;

    @Schema(description = "审核意见")
    private String reviewNote;

}
