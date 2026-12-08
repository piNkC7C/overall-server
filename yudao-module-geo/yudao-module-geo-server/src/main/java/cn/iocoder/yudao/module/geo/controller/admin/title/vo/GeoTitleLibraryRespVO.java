package cn.iocoder.yudao.module.geo.controller.admin.title.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 标题库 Response VO")
@Data
public class GeoTitleLibraryRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "标题数")
    private Integer titleCount;
    @Schema(description = "关联关键词库")
    private Long keywordLibraryId;
    @Schema(description = "是否 AI 生成")
    private Boolean isAiGenerated;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
