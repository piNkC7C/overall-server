package cn.iocoder.yudao.module.geo.controller.admin.channel.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 发布源混合列表分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoChannelUnifiedPageReqVO extends PageParam {

    @Schema(description = "名称", example = "LinkedIn")
    private String name;

    @Schema(description = "平台类型：builtin / custom；空=全部", example = "builtin")
    private String sourceKind;

    @Schema(description = "发布方式：social / wordpress / third_party_api", example = "social")
    private String publishMethod;

}
