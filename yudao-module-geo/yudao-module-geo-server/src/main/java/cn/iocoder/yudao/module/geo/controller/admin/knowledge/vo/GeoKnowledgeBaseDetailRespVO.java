package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO 知识库详情 Response VO")
@Data
public class GeoKnowledgeBaseDetailRespVO {

    @Schema(description = "知识库基础信息")
    private GeoKnowledgeBaseRespVO knowledgeBase;

    @Schema(description = "切片预览列表")
    private List<GeoKnowledgeChunkRespVO> chunks;

}
