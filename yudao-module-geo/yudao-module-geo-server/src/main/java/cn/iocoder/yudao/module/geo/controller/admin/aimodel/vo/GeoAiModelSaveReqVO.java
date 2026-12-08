package cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO AI 模型新增/修改 Request VO")
@Data
public class GeoAiModelSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "名称不能为空")
    private String name;
    @Schema(description = "模型 ID", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "模型 ID不能为空")
    private String modelId;
    @Schema(description = "chat/embedding", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "chat/embedding不能为空")
    private String modelType;
    @Schema(description = "API 地址", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "API 地址不能为空")
    private String apiUrl;
    @Schema(description = "API Key")
    private String apiKey;
    @Schema(description = "故障转移优先级")
    private Integer failoverPriority;
    @Schema(description = "最大 tokens")
    private Integer maxTokens;
    @Schema(description = "active/inactive")
    private String status;

}
