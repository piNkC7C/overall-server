package cn.iocoder.yudao.module.geo.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "社媒账号")
@Data
public class GeoSocialAccountRespVO {
    private Long id;
    private String platformCode;
    private String name;
    private String status;
}
