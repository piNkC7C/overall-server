package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - GEO 生成项目问题预览 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoProjectQuestionPreviewRespVO {

    @Schema(description = "统计信息")
    private Stats stats;

    @Schema(description = "候选问题列表")
    private List<Candidate> candidates;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Stats {
        @Schema(description = "总数")
        private int total;
        @Schema(description = "可写入数")
        private int available;
        @Schema(description = "重复数")
        private int duplicates;
        @Schema(description = "无效数")
        private int invalid;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Candidate {
        @Schema(description = "序号")
        private int index;
        @Schema(description = "来源关键词")
        private String keyword;
        @Schema(description = "模板键")
        private String templateKey;
        @Schema(description = "模板名称")
        private String templateName;
        @Schema(description = "生成的问题文本")
        private String text;
        @Schema(description = "字符长度")
        private int length;
        @Schema(description = "是否合法")
        private boolean valid;
        @Schema(description = "是否重复")
        private boolean duplicate;
        @Schema(description = "缺失的必填变量名列表")
        private List<String> missingVariables;
    }

}
