package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "管理后台 - GEO AI 生成标题预览 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoAiTitlePreviewRespVO {

    @Schema(description = "源关键词库编号")
    private Long libraryId;

    @Schema(description = "源关键词库名称")
    private String libraryName;

    @Schema(description = "实际生成语言")
    private String language;

    @Schema(description = "是否触发了算法侧降级")
    private Boolean fallbackUsed;

    @Schema(description = "汇总统计")
    private Stats stats;

    @Schema(description = "候选标题列表")
    private List<Candidate> candidates;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Stats {
        @Schema(description = "总候选数")
        private Integer total;
        @Schema(description = "可用数量")
        private Integer available;
        @Schema(description = "重复数量")
        private Integer duplicates;
        @Schema(description = "无效数量")
        private Integer invalid;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Candidate {
        @Schema(description = "序号")
        private Integer index;
        @Schema(description = "标题文本")
        private String text;
        @Schema(description = "关联关键词")
        private String keyword;
        @Schema(description = "标题字符数")
        private Integer length;
        @Schema(description = "是否有效")
        private Boolean valid;
        @Schema(description = "是否与前序候选重复")
        private Boolean duplicate;
    }

}
