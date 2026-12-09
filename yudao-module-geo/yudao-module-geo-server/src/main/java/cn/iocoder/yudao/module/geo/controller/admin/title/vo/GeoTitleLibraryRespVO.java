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
    @Schema(description = "来源：manual / url_import / pasted_import / question_template")
    private String source;
    @Schema(description = "绑定的 AI 监测项目编号")
    private Long aimonitorProjectId;
    @Schema(description = "绑定的 AI 监测项目名称")
    private String aimonitorProjectName;
    @Schema(description = "标题数")
    private Integer titleCount;
    @Schema(description = "AI 生成标题数")
    private Integer aiTitleCount;
    @Schema(description = "问题标题数")
    private Integer questionTitleCount;
    @Schema(description = "关联关键词库编号")
    private Long keywordLibraryId;
    @Schema(description = "关联关键词库名称")
    private String keywordLibraryName;
    @Schema(description = "是否 AI 生成")
    private Boolean isAiGenerated;
    @Schema(description = "关联任务数")
    private Integer taskReferenceCount;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
