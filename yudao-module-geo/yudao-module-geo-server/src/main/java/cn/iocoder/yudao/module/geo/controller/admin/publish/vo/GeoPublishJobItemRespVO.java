package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "发布任务明细")
@Data
public class GeoPublishJobItemRespVO {
    private Long id;
    private Long jobId;
    private Long articleId;
    private String articleTitle;
    private String targetType;
    private String targetLabel;
    private String platformCode;
    private Long socialAccountId;
    private Long channelId;
    private Long siteId;
    private String status;
    private String remoteUrl;
    private String errorMessage;
    private Integer sort;
}
