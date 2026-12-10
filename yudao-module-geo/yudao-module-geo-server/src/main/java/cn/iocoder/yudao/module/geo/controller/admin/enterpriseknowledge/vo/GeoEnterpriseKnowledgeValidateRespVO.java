package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - GEO 资料整理合规校验 Response VO")
@Data
public class GeoEnterpriseKnowledgeValidateRespVO {

    @Schema(description = "校验结果数")
    private Integer validationCount;

    @Schema(description = "校验结果列表")
    private List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> validationItems = new ArrayList<>();

}
