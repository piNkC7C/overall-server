package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - GEO URL 导入 Response VO")
@Data
public class GeoUrlImportJobRespVO {

    private Long id;
    private String sourceMode;
    private String url;
    private String normalizedUrl;
    private String sourceDomain;
    private String pastedContent;
    private String projectName;
    private String sourceLabel;
    private String notes;
    private String outputsJson;
    private String status;
    private String currentStep;
    private Integer progressPercent;
    private String resultJson;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime createTime;
    private List<GeoUrlImportJobLogRespVO> logs;

}
