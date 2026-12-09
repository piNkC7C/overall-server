package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - GEO 确认写入项目问题 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoProjectQuestionConfirmRespVO {

    @Schema(description = "新建标题库编号")
    private Long titleLibraryId;

    @Schema(description = "写入条数")
    private int inserted;

}
