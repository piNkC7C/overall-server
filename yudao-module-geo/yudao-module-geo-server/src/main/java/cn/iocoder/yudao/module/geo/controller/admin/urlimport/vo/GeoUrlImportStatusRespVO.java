package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - GEO URL 导入进度")
@Data
public class GeoUrlImportStatusRespVO {

    private Long id;
    private String status;
    private String currentStep;
    private Integer progressPercent;
    private String errorMessage;
    private Boolean resultReady;
    private LocalDateTime finishedAt;
    private List<GeoUrlImportJobLogRespVO> logs;

}
