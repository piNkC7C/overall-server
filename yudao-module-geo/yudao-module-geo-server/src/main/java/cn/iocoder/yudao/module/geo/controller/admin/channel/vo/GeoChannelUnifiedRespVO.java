package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 发布源混合列表行 Response VO")
@Data
public class GeoChannelUnifiedRespVO {

    @Schema(description = "行类型：platform / custom", example = "platform")
    private String rowKind;

    @Schema(description = "编号", example = "92001")
    private Long id;

    @Schema(description = "内置平台编码（仅 platform）", example = "linkedin")
    private String code;

    @Schema(description = "名称（自定义源用户填写；内置也可作英文兜底）", example = "LinkedIn")
    private String name;

    @Schema(description = "英文名称（内置社媒）", example = "LinkedIn")
    private String nameEn;

    @Schema(description = "中文名称（内置社媒）", example = "领英")
    private String nameZh;

    @Schema(description = "平台类型：builtin / custom", example = "builtin")
    private String sourceKind;

    @Schema(description = "发布方式：social / wordpress / third_party_api", example = "social")
    private String publishMethod;

    @Schema(description = "Logo URL")
    private String logoUrl;

    @Schema(description = "平台/站点链接")
    private String platformUrl;

    @Schema(description = "域名")
    private String domain;

    @Schema(description = "连接根 URL")
    private String endpointUrl;

    @Schema(description = "是否可配置账号（内置社媒）", example = "true")
    private Boolean accountConfigurable;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
