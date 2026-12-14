package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 资料整理项目 Response VO")
@Data
public class GeoEnterpriseKnowledgeRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "状态：draft/queued/processing/reviewing/published/failed")
    private String status;
    @Schema(description = "草稿内容")
    private String draftContent;
    @Schema(description = "算法侧项目编号")
    private Long algorithmProjectId;
    @Schema(description = "原始资料份数")
    private Integer sourcesCount;
    @Schema(description = "修订版本数")
    private Integer revisionsCount;
    @Schema(description = "已发布知识库编号")
    private Long publishedKnowledgeBaseId;
    @Schema(description = "已发布知识库是否仍存在（未软删）；false 时前端按首次发布处理")
    private Boolean publishedKnowledgeBaseExists;
    @Schema(description = "AI 模型")
    private Long aiModelId;
    @Schema(description = "错误信息")
    private String errorMessage;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
