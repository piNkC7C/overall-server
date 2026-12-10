package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO AI 生成标题确认入库 Request VO")
@Data
public class GeoAiTitleConfirmReqVO {

    @Schema(description = "源关键词库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Keyword library is required.")
    private Long libraryId;

    @Schema(description = "目标已有标题库编号；为空时自动新建标题库")
    private Long targetTitleLibraryId;

    @Schema(description = "新建标题库名称（未指定 targetTitleLibraryId 时使用）")
    @Size(max = 100, message = "Title library name cannot exceed 100 characters.")
    private String titleLibraryName;

    @Schema(description = "选中的候选标题条目", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "Please select at least one candidate title.")
    @Size(max = 50, message = "At most 50 titles can be saved at once.")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "标题文本", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Title cannot be blank.")
        @Size(max = 200, message = "Title cannot exceed 200 characters.")
        private String title;

        @Schema(description = "关联关键词")
        private String keyword;
    }

}
