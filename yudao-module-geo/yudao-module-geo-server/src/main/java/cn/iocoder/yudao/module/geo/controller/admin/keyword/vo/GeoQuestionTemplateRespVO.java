package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - GEO 项目问题模板 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoQuestionTemplateRespVO {

    @Schema(description = "自定义模板编号（内置模板为空）")
    private Long id;
    @Schema(description = "是否内置模板")
    private boolean builtIn;
    @Schema(description = "模板键")
    private String key;
    @Schema(description = "模板名称（中文）")
    private String name;
    @Schema(description = "模板名称（英文）")
    private String nameEn;
    @Schema(description = "分类")
    private String category;
    @Schema(description = "模板表达式（含 {关键词} 等变量）")
    private String pattern;
    @Schema(description = "所需变量名列表（不含 {关键词}）")
    private List<String> variables;
    @Schema(description = "可选变量名列表（未填写时自动省略）")
    private List<String> optionalVariables;

}
