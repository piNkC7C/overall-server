package cn.iocoder.yudao.module.geo.controller.admin.article.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - GEO 草稿批量操作 Request VO")
@Data
public class GeoArticleDraftBatchReqVO {

    @Schema(description = "草稿编号列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "草稿编号列表不能为空")
    private List<Long> ids;

}
