package cn.iocoder.yudao.module.geo.controller.admin.site.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 站点 Response VO")
@Data
public class GeoSiteRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "站点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Acme")
    private String name;

    @Schema(description = "主域名", example = "www.example.com")
    private String primaryDomain;

    @Schema(description = "状态", example = "draft")
    private String status;

    @Schema(description = "投放区域", example = "global")
    private String deliveryRegion;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
