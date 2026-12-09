package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 关键词库 Response VO")
@Data
public class GeoKeywordLibraryRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "来源：manual/url_import/pasted_import")
    private String source;
    @Schema(description = "绑定的 AI 监测项目编号")
    private Long aimonitorProjectId;
    @Schema(description = "绑定的 AI 监测项目名称")
    private String aimonitorProjectName;
    @Schema(description = "词条数")
    private Integer keywordCount;
    @Schema(description = "关联生成任务数（预留缺口）")
    private Integer taskReferenceCount;
    @Schema(description = "累计使用次数（预留缺口）")
    private Integer usageCount;
    @Schema(description = "关联标题库数量")
    private Integer titleLibraryCount;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
