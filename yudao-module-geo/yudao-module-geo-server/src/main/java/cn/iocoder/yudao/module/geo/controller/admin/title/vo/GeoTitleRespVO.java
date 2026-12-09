package cn.iocoder.yudao.module.geo.controller.admin.title.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 标题 Response VO")
@Data
public class GeoTitleRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "库编号")
    private Long libraryId;
    @Schema(description = "标题")
    private String title;
    @Schema(description = "是否 AI 生成")
    private Boolean isAiGenerated;
    @Schema(description = "模板类型（如 common_question）")
    private String templateType;
    @Schema(description = "模板键")
    private String templateKey;
    @Schema(description = "来源关键词")
    private String keyword;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
