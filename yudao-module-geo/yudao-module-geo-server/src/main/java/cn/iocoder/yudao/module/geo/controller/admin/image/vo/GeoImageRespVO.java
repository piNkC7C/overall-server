package cn.iocoder.yudao.module.geo.controller.admin.image.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 图片 Response VO")
@Data
public class GeoImageRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "库编号")
    private Long libraryId;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "URL")
    private String url;
    @Schema(description = "MIME")
    private String mimeType;
    @Schema(description = "大小")
    private Long fileSize;
    @Schema(description = "宽度（px）")
    private Integer width;
    @Schema(description = "高度（px）")
    private Integer height;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
