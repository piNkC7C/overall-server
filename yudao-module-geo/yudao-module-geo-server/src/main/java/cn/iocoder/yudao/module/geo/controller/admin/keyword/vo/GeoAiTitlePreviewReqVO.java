package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO AI 生成标题预览 Request VO")
@Data
public class GeoAiTitlePreviewReqVO {

    @Schema(description = "源关键词库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "Keyword library is required.")
    private Long libraryId;

    @Schema(description = "选中的关键词编号列表（最多 50 个）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "Please select at least one keyword.")
    @Size(max = 50, message = "At most 50 keywords can be selected.")
    private List<Long> keywordIds;

    @Schema(description = "期望生成标题数量（1-50）", example = "20")
    @Min(value = 1, message = "Title count must be between 1 and 50.")
    @Max(value = 50, message = "Title count must be between 1 and 50.")
    private Integer titleCount = 20;

    @Schema(description = "标题风格：professional / attractive / seo / creative / question", example = "seo")
    @Pattern(regexp = "^(professional|attractive|seo|creative|question)$", message = "Invalid title style.")
    private String titleStyle = "seo";

    @Schema(description = "补充要求（可选，最多 2000 字符）")
    @Size(max = 2000, message = "Additional requirements cannot exceed 2000 characters.")
    private String customPrompt;

    @Schema(description = "可选关联的来源问题编号（来自问题标题库）")
    private Long questionTitleId;

    @Schema(description = "目标输出语言（可选，如 zh-CN / en-US）", example = "en-US")
    @Size(max = 20, message = "Language code cannot exceed 20 characters.")
    private String language;

}
