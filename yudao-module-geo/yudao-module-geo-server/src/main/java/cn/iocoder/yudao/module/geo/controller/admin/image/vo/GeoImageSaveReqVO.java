package cn.iocoder.yudao.module.geo.controller.admin.image.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - GEO 图片新增/修改 Request VO")
@Data
public class GeoImageSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "库编号", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotNull(message = "库编号不能为空")
    private Long libraryId;
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "名称不能为空")
    private String name;
    @Schema(description = "URL", requiredMode = Schema.RequiredMode.REQUIRED)

    @NotEmpty(message = "URL不能为空")
    private String url;
    @Schema(description = "MIME")
    private String mimeType;
    @Schema(description = "大小")
    private Long fileSize;
    @Schema(description = "宽度（px）")
    private Integer width;
    @Schema(description = "高度（px）")
    private Integer height;

}
