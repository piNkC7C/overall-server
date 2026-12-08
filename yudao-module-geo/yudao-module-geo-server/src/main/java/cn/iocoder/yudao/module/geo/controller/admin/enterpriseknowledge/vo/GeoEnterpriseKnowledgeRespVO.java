package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 企业知识 Response VO")
@Data
public class GeoEnterpriseKnowledgeRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "draft/published")
    private String status;
    @Schema(description = "草稿内容")
    private String draftContent;
    @Schema(description = "已发布知识库")
    private Long publishedKnowledgeBaseId;
    @Schema(description = "AI 模型")
    private Long aiModelId;
    @Schema(description = "错误信息")
    private String errorMessage;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
