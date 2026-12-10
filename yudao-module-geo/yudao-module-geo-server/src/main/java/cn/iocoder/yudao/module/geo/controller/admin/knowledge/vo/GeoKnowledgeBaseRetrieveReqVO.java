package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - GEO 知识库语义检索测试 Request VO")
@Data
public class GeoKnowledgeBaseRetrieveReqVO {

    @Schema(description = "知识库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "知识库编号不能为空")
    private Long id;

    @Schema(description = "检索问题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "检索问题不能为空")
    private String query;

    @Schema(description = "返回条数（1-20）", example = "5")
    @Min(value = 1, message = "返回条数最小为 1")
    @Max(value = 20, message = "返回条数最大为 20")
    private Integer topK;

}
