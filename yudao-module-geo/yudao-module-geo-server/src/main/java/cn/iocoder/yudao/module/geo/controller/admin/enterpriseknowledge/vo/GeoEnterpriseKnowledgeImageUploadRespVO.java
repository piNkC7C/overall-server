package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理编辑器插图上传 Response VO")
@Data
public class GeoEnterpriseKnowledgeImageUploadRespVO {

    @Schema(description = "图片访问地址")
    private String url;

    @Schema(description = "存储相对路径")
    private String storagePath;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "替代文本")
    private String alt;

    @Schema(description = "可直接插入正文的 Markdown 图片语法")
    private String markdown;

    @Schema(description = "图片宽度")
    private Integer width;

    @Schema(description = "图片高度")
    private Integer height;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

}
