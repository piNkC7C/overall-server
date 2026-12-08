package cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO URL 导入日志")
@Data
public class GeoUrlImportJobLogRespVO {

    private Long id;
    private String step;
    private String level;
    private String message;
    private LocalDateTime createTime;

}
