package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 关键词库 Response VO")
@Data
public class GeoKeywordLibraryRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "词条数")
    private Integer keywordCount;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
