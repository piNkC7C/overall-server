package cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - AI 监测项目创建 Request VO（转发算法 POST /api/v2/projects）")
@Data
public class AimonitorProjectCreateReqVO {

    @Schema(description = "品牌名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Apple")
    @NotBlank(message = "Brand name is required.")
    private String brandName;

    @Schema(description = "官网", example = "https://www.apple.com/")
    private String website;

    @Schema(description = "项目展示名")
    private String name;

    @Schema(description = "国家代码", example = "US")
    private String country;

    @Schema(description = "AI 提问语言；空表示按国家自动匹配", example = "en")
    private String queryLanguage;

    @Schema(description = "报告输出语言", example = "zh")
    private String reportLanguage;

    @Schema(description = "监测平台", example = "[\"chatgpt\",\"gemini\",\"google_aio\"]")
    private List<String> platforms;

    @Schema(description = "品类")
    private String category;

    @Schema(description = "生意类型", example = "b2c")
    private String businessType;

    @Schema(description = "服务区域")
    private String serviceArea;

    @Schema(description = "官方域名")
    private List<String> officialDomains;

    @Schema(description = "品牌别名")
    private List<String> aliases;

    @Schema(description = "竞品列表")
    private List<String> seedCompetitors;

    @Schema(description = "关联关键词")
    private List<String> keywords;

    @Schema(description = "品牌简介")
    private String summary;

    @Schema(description = "创建后是否立即扫描", example = "true")
    private Boolean startScan;

    @Schema(description = "备注")
    private String remark;

}
