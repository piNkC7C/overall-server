package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @Schema(description = "是否写入修改记录（仅「立即保存」为 true；发布前静默落库为 false）")
    private Boolean recordRevision;

    @Schema(description = "修改记录标题（类 git commit message；recordRevision=true 时使用，最多 80 字）")
    @Size(max = 80, message = "修改记录标题不能超过 80 字")
    private String revisionSummary;

}
