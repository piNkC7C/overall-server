package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - GEO 资料整理项目详情 Response VO")
@Data
public class GeoEnterpriseKnowledgeDetailRespVO {

    @Schema(description = "项目基本信息")
    private GeoEnterpriseKnowledgeRespVO project;

    @Schema(description = "草稿是否已就绪")
    private Boolean draftReady;

    @Schema(description = "草稿生成进度")
    private ProgressVO progress;

    @Schema(description = "合规与结构校验结果列表")
    private List<ValidationItemVO> validationItems = new ArrayList<>();

    @Schema(description = "原始资料来源列表")
    private List<SourceVO> sources = new ArrayList<>();

    @Schema(description = "修订历史列表")
    private List<RevisionVO> revisions = new ArrayList<>();

    @Data
    @Schema(description = "生成进度")
    public static class ProgressVO {
        @Schema(description = "当前节点")
        private String step;
        @Schema(description = "进度百分比（0-100）")
        private Integer progress;
        @Schema(description = "状态说明")
        private String message;
        @Schema(description = "更新时间")
        private String updatedAt;
    }

    @Data
    @Schema(description = "校验条目")
    public static class ValidationItemVO {
        @Schema(description = "所属章节")
        private String section;
        @Schema(description = "严重级别：info/warning/danger/success")
        private String level;
        @Schema(description = "提示说明")
        private String message;
    }

    @Data
    @Schema(description = "原始资料来源")
    public static class SourceVO {
        @Schema(description = "编号")
        private Long id;
        @Schema(description = "原始名称")
        private String originalName;
        @Schema(description = "文件路径")
        private String filePath;
        @Schema(description = "文件类型")
        private String fileType;
        @Schema(description = "正文摘要或内容")
        private String content;
        @Schema(description = "字数")
        private Integer characterCount;
        @Schema(description = "排序")
        private Integer sortOrder;
    }

    @Data
    @Schema(description = "修订记录")
    public static class RevisionVO {
        @Schema(description = "修订编号")
        private Long id;
        @Schema(description = "修订摘要")
        private String summary;
        @Schema(description = "修订来源：ai_generate/manual/restore（publish 历史数据可能仍存在）")
        private String source;
        @Schema(description = "该版本 Markdown 正文")
        private String content;
        @Schema(description = "是否为已发布到知识库的版本")
        private Boolean publishedToLibrary;
        @Schema(description = "内容哈希")
        private String contentHash;
        @Schema(description = "操作人编号")
        private Long createdByAdminId;
        @Schema(description = "创建时间")
        private String createdAt;
    }

}
