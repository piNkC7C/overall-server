package cn.iocoder.yudao.module.geo.controller.admin.title.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - GEO 标题分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GeoTitlePageReqVO extends PageParam {

    @Schema(description = "库编号")
    private Long libraryId;
    @Schema(description = "标题")
    private String title;
    @Schema(description = "是否 AI 生成")
    private Boolean isAiGenerated;
    @Schema(description = "模板类型（如 common_question）")
    private String templateType;

}
