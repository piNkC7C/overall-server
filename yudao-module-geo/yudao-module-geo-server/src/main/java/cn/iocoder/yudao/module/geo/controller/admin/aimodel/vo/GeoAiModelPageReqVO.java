package cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO AI 模型分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoAiModelPageReqVO extends PageParam {

    @Schema(description = "名称")
    private String name;
    @Schema(description = "chat/embedding")
    private String modelType;
    @Schema(description = "active/inactive")
    private String status;

}
