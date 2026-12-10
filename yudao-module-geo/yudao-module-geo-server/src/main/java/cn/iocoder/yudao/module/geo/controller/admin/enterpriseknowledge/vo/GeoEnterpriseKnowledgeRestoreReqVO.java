package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理恢复历史修订 Request VO")
@Data
public class GeoEnterpriseKnowledgeRestoreReqVO {

    @Schema(description = "项目编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "项目编号不能为空")
    private Long id;

    @Schema(description = "修订版本编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "修订版本编号不能为空")
    private Long revisionId;

}
