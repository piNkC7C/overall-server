package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理发布到知识库 Request VO")
@Data
public class GeoEnterpriseKnowledgePublishReqVO {

    @Schema(description = "项目编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "项目编号不能为空")
    private Long id;

    @Schema(description = "可选，最新 Markdown 草稿正文；为空则使用已保存草稿")
    private String content;

    @Schema(description = "可选，从指定修订版本发布；传入时优先使用该版本正文")
    private Long revisionId;

    @Schema(description = "可选，首次创建知识库时绑定的 AI 监测项目编号；再次发布不修改已有绑定")
    private Long aimonitorProjectId;

}
