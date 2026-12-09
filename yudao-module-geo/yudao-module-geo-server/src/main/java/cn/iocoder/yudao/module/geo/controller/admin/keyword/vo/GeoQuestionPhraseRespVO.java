package cn.iocoder.yudao.module.geo.controller.admin.keyword.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - GEO 项目问题组合词组 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoQuestionPhraseRespVO {

    @Schema(description = "词组编号")
    private Long id;
    @Schema(description = "词组分类")
    private String type;
    @Schema(description = "词组内容")
    private String value;

}
