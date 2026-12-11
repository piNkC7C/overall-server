package cn.iocoder.yudao.module.geo.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO 内容生产任务新增/修改 Request VO")
@Data
public class GeoTaskSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 128, message = "任务名称长度不能超过 128")
    private String name;

    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;

    @Schema(description = "标题库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "请选择标题库")
    private Long titleLibraryId;

    @Schema(description = "关联知识库编号列表（最多5个）")
    private List<Long> knowledgeBaseIds;

    @Schema(description = "图片库编号")
    private Long imageLibraryId;

    @Schema(description = "每篇配图数量（0-5）")
    @Min(value = 0, message = "配图数量不能小于 0")
    @Max(value = 5, message = "配图数量不能超过 5")
    private Integer imageCount;

    @Schema(description = "指定作者编号")
    private Long authorId;

    @Schema(description = "内容分类编号")
    private Long categoryId;

    @Schema(description = "引用的提示词模板编号")
    private Long promptId;

    @Schema(description = "引用的内置提示词模板键")
    @Size(max = 64)
    private String promptPresetKey;

    @Schema(description = "提示词模板正文")
    private String promptTemplate;

    @Schema(description = "系统提示词")
    private String systemPrompt;

    @Schema(description = "目标生成语言")
    @Size(max = 20)
    private String language;

    @Schema(description = "生成后是否需要人工审核")
    private Boolean needReview;

    @Schema(description = "自动生产间隔（分钟）")
    @Min(value = 1, message = "生产间隔至少 1 分钟")
    @Max(value = 525600, message = "生产间隔不能超过 525600 分钟")
    private Integer publishIntervalMinutes;

    @Schema(description = "文章生成总数上限")
    @Min(value = 1, message = "文章上限至少 1 篇")
    @Max(value = 10000, message = "文章上限不能超过 10000")
    private Integer articleLimit;

    @Schema(description = "草稿池上限")
    @Min(value = 1, message = "草稿池上限至少 1 篇")
    @Max(value = 1000, message = "草稿池上限不能超过 1000")
    private Integer draftLimit;

    @Schema(description = "标题用尽后是否循环")
    private Boolean isLoop;

    @Schema(description = "任务状态：active/paused")
    private String status;

}
