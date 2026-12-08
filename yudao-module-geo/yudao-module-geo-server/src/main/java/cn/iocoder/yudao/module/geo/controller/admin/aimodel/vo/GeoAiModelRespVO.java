package cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO AI 模型 Response VO")
@Data
public class GeoAiModelRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "模型 ID")
    private String modelId;
    @Schema(description = "chat/embedding")
    private String modelType;
    @Schema(description = "API 地址")
    private String apiUrl;
    @Schema(description = "API Key")
    private String apiKey;
    @Schema(description = "故障转移优先级")
    private Integer failoverPriority;
    @Schema(description = "最大 tokens")
    private Integer maxTokens;
    @Schema(description = "active/inactive")
    private String status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
