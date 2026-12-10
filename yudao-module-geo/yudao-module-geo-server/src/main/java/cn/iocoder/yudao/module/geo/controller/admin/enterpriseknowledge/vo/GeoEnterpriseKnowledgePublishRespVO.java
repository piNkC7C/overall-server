package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理发布到知识库 Response VO")
@Data
public class GeoEnterpriseKnowledgePublishRespVO {

    @Schema(description = "正式知识库编号")
    private Long knowledgeBaseId;

    @Schema(description = "生成切片数")
    private Integer chunkCount;

    @Schema(description = "切片或向量化告警信息（无错则为空）")
    private String chunkError;

}
