package cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO 知识库语义检索测试 Response VO")
@Data
public class GeoKnowledgeBaseRetrieveRespVO {

    @Schema(description = "召回命中列表")
    private List<Hit> hits;

    @Data
    public static class Hit {
        @Schema(description = "切片编号")
        private Long chunkId;
        @Schema(description = "切片标题")
        private String chunkTitle;
        @Schema(description = "切片正文")
        private String content;
        @Schema(description = "相似度分数")
        private Double score;
    }

}
