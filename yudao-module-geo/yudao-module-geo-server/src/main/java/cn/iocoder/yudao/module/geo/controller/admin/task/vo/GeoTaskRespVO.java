package cn.iocoder.yudao.module.geo.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - GEO 内容生产任务 Response VO")
@Data
public class GeoTaskRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "任务名称")
    private String name;
    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;
    @Schema(description = "标题库编号")
    private Long titleLibraryId;
    @Schema(description = "标题库名称")
    private String titleLibraryName;
    @Schema(description = "关联知识库编号列表")
    private List<Long> knowledgeBaseIds;
    @Schema(description = "图片库编号")
    private Long imageLibraryId;
    @Schema(description = "图片库名称")
    private String imageLibraryName;
    @Schema(description = "每篇配图数量")
    private Integer imageCount;
    @Schema(description = "作者编号")
    private Long authorId;
    @Schema(description = "作者姓名")
    private String authorName;
    @Schema(description = "内容分类编号")
    private Long categoryId;
    @Schema(description = "内容分类名称")
    private String categoryName;
    @Schema(description = "提示词模板编号")
    private Long promptId;
    @Schema(description = "内置提示词模板键")
    private String promptPresetKey;
    @Schema(description = "提示词模板正文")
    private String promptTemplate;
    @Schema(description = "系统提示词")
    private String systemPrompt;
    @Schema(description = "目标生成语言")
    private String language;
    @Schema(description = "是否需人工审核")
    private Boolean needReview;
    @Schema(description = "自动生产间隔（分钟）")
    private Integer publishIntervalMinutes;
    @Schema(description = "文章总数上限")
    private Integer articleLimit;
    @Schema(description = "草稿池上限")
    private Integer draftLimit;
    @Schema(description = "是否循环使用标题")
    private Boolean isLoop;
    @Schema(description = "任务状态：active/paused")
    private String status;
    @Schema(description = "已生成文章数")
    private Integer createdCount;
    @Schema(description = "标题消费游标")
    private Integer titleCursor;
    @Schema(description = "草稿数（待审核）")
    private Long draftCount;
    @Schema(description = "定稿数（审核通过）")
    private Long finalCount;
    @Schema(description = "当前是否正在生成")
    private Boolean running;
    @Schema(description = "最近运行时间")
    private LocalDateTime lastRunTime;
    @Schema(description = "下次计划运行时间")
    private LocalDateTime nextRunTime;
    @Schema(description = "最近错误信息")
    private String lastErrorMessage;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
