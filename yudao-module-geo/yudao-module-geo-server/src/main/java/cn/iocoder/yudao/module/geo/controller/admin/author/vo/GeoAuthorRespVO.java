package cn.iocoder.yudao.module.geo.controller.admin.author.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - GEO 作者 Response VO")
@Data
public class GeoAuthorRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "姓名")
    private String name;
    @Schema(description = "简介")
    private String bio;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "网站")
    private String website;
    @Schema(description = "社交链接")
    private String socialLinks;
    @Schema(description = "署名文章数")
    private Long articleCount;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
