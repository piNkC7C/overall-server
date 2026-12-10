package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - GEO 资料整理状态轮询 Response VO")
@Data
public class GeoEnterpriseKnowledgeStatusRespVO {

    @Schema(description = "状态")
    private String status;

    @Schema(description = "草稿是否就绪")
    private Boolean draftReady;

    @Schema(description = "前端是否需要重新拉取完整详情")
    private Boolean reload;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "原始资料份数")
    private Integer sourcesCount;

    @Schema(description = "修订版本数")
    private Integer revisionsCount;

    @Schema(description = "生成进度详情")
    private GeoEnterpriseKnowledgeDetailRespVO.ProgressVO progress;

}
