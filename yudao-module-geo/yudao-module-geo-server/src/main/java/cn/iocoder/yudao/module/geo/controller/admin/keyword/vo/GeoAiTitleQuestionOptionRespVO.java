package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - GEO AI 生成标题可选来源问题 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoAiTitleQuestionOptionRespVO {

    @Schema(description = "问题标题编号")
    private Long id;

    @Schema(description = "问题标题文本")
    private String title;

}
