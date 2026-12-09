package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - GEO 生成项目问题预览 Request VO")
@Data
public class GeoProjectQuestionPreviewReqVO {

    @Schema(description = "关键词库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关键词库编号不能为空")
    private Long libraryId;

    @Schema(description = "选中的关键词编号列表")
    private List<Long> keywordIds;

    @Schema(description = "选中的问题模板键列表")
    private List<String> templateKeys;

    @Schema(description = "自定义问题模板表达式（可选）")
    private String customPattern;

    @Schema(description = "模板变量键值表")
    private Map<String, String> variables;

    @Schema(description = "选中的组合词组编号列表（替代同名变量展开组合）")
    private List<Long> phraseIds;

}
