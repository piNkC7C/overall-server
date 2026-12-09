package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO 确认写入项目问题 Request VO")
@Data
public class GeoProjectQuestionConfirmReqVO {

    @Schema(description = "关键词库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关键词库编号不能为空")
    private Long libraryId;

    @Schema(description = "追加到的已有标题库编号（为空时新建标题库）")
    private Long targetTitleLibraryId;

    @Schema(description = "新建标题库名称（新建模式必填）")
    @Size(max = 100, message = "标题库名称不能超过 100 个字符")
    private String titleLibraryName;

    @Schema(description = "确认入库的问题列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请至少选择一条可写入的问题")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {
        @Schema(description = "问题标题文本", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "标题不能为空")
        @Size(max = 200, message = "标题不能超过 200 个字符")
        private String title;

        @Schema(description = "来源关键词")
        private String keyword;

        @Schema(description = "模板键")
        private String templateKey;
    }

}
