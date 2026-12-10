package cn.iocoder.yudao.module.geo.controller.admin.image.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 图片库 Response VO")
@Data
public class GeoImageLibraryRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "图片数")
    private Integer imageCount;
    @Schema(description = "占用存储总字节数")
    private Long totalSize;
    @Schema(description = "最新图片上传时间")
    private LocalDateTime latestImageTime;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
