package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - GEO 自定义发布源新增/修改 Request VO")
@Data
public class GeoChannelSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "发布源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Acme WordPress")
    @NotBlank(message = "发布源名称不能为空")
    @Size(max = 120, message = "发布源名称长度不能超过 120")
    private String name;

    @Schema(description = "发布方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "wordpress")
    @NotBlank(message = "发布方式不能为空")
    private String publishMethod;

    @Schema(description = "目标域名（社媒可从平台链接推导）", example = "blog.example.com")
    @Size(max = 255, message = "目标域名长度不能超过 255")
    private String domain;

    @Schema(description = "连接根 URL（社媒可与平台链接相同）", example = "https://blog.example.com")
    @Size(max = 500, message = "连接根 URL 长度不能超过 500")
    private String endpointUrl;

    @Schema(description = "状态（产品无启停，服务端固定 active）", example = "active", hidden = true)
    private String status;

    @Schema(description = "说明")
    @Size(max = 1000, message = "说明长度不能超过 1000")
    private String description;

    @Schema(description = "非密连接配置")
    private Map<String, Object> config;

    @Schema(description = "凭证明文（创建时按需必填；更新留空表示不改）")
    @Size(max = 256, message = "凭证长度不能超过 256")
    private String secret;

}
