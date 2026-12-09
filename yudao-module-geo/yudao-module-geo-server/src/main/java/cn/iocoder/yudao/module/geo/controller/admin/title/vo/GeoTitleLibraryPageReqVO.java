package cn.iocoder.yudao.module.geo.controller.admin.title.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 标题库分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoTitleLibraryPageReqVO extends PageParam {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "绑定的 AI 监测项目编号")
    private Long aimonitorProjectId;

}
