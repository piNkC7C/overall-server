package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 关键词库分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoKeywordLibraryPageReqVO extends PageParam {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "绑定的 AI 监测项目编号", example = "10")
    private Long aimonitorProjectId;

}
