package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 关键词库新增/修改 Request VO")
@Data
public class GeoKeywordLibrarySaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "名称不能为空")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "绑定的 AI 监测项目编号", example = "10")
    private Long aimonitorProjectId;

}
