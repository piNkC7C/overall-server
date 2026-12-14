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

    @Schema(description = "是否覆盖已有知识库；false 表示新建（含原目标已失效后重建）")
    private Boolean overwritten;

    @Schema(description = "原绑定知识库已删除，本次为重建")
    private Boolean reboundAfterMissing;

}
