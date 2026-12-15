package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - GEO 自定义发布源 Response VO")
@Data
public class GeoChannelRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "发布源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Acme WordPress")
    private String name;

    @Schema(description = "发布方式", example = "wordpress")
    private String publishMethod;

    @Schema(description = "目标域名", example = "blog.example.com")
    private String domain;

    @Schema(description = "连接根 URL", example = "https://blog.example.com")
    private String endpointUrl;

    @Schema(description = "状态", example = "active")
    private String status;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "非密连接配置")
    private Map<String, Object> config;

    @Schema(description = "是否已配置凭证", example = "true")
    private Boolean secretConfigured;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
