package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 知识库 Response VO")
@Data
public class GeoKnowledgeBaseRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "正文")
    private String content;

    @Schema(description = "文档类型：markdown / word / text")
    private String fileType;

    @Schema(description = "关联 AI 监测项目编号")
    private Long aimonitorProjectId;

    @Schema(description = "关联 AI 监测项目名称")
    private String aimonitorProjectName;

    @Schema(description = "来源名称")
    private String sourceName;

    @Schema(description = "来源 URL")
    private String sourceUrl;

    @Schema(description = "字符数")
    private Integer characterCount;

    @Schema(description = "字数")
    private Integer wordCount;

    @Schema(description = "切片数")
    private Integer chunkCount;

    @Schema(description = "已向量化切片数")
    private Integer vectorizedChunkCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
