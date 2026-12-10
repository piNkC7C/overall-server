package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理统计汇总 Response VO")
@Data
public class GeoEnterpriseKnowledgeSummaryRespVO {

    @Schema(description = "项目总数")
    private Long total;

    @Schema(description = "准备/生成中数量（draft/queued/processing）")
    private Long preparing;

    @Schema(description = "校对中数量")
    private Long reviewing;

    @Schema(description = "已发布数量")
    private Long published;

    @Schema(description = "生成失败数量")
    private Long failed;

}
