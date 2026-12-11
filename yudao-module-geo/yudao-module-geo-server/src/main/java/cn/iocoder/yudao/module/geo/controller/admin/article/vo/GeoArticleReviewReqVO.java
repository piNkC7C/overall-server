package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - GEO 文章人工审核 Request VO")
@Data
public class GeoArticleReviewReqVO {

    @Schema(description = "审核状态：approved/rejected/pending", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "审核状态不能为空")
    private String reviewStatus;

    @Schema(description = "审核意见")
    @Size(max = 500, message = "审核意见长度不能超过 500")
    private String reviewNote;

}
