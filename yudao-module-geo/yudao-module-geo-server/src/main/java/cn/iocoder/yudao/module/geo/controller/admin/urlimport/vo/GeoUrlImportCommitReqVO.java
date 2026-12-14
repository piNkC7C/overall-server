package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO AI 采集发布资产库 Request VO（可多次）")
@Data
public class GeoUrlImportCommitReqVO {

    @Schema(description = "绑定的 AI 监测项目编号（可选）", example = "1")
    private Long aimonitorProjectId;

    @Schema(description = "是否将知识入库（缺省 true）", example = "true")
    private Boolean includeKnowledge;

    @Schema(description = "手动选择要入库的关键词列表（null 表示全部，空列表表示不入库）")
    private List<String> selectedKeywords;

    @Schema(description = "手动选择要入库的标题列表（null 表示全部，空列表表示不入库）")
    private List<String> selectedTitles;

}
