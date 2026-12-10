package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理草稿保存/校验 Request VO")
@Data
public class GeoEnterpriseKnowledgeDraftReqVO {

    @Schema(description = "项目编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "项目编号不能为空")
    private Long id;

    @Schema(description = "Markdown 草稿正文", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "草稿内容不能为空")
    private String content;

}
