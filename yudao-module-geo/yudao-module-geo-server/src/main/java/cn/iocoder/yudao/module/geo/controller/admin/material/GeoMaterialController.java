package cn.iocoder.yudao.module.geo.controller.admin.material;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.geo.controller.admin.material.vo.GeoMaterialSummaryRespVO;
import cn.iocoder.yudao.module.geo.service.material.GeoMaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 资产概览")
@RestController
@RequestMapping("/geo/material")
@Validated
public class GeoMaterialController {

    @Resource
    private GeoMaterialService materialService;

    @GetMapping("/summary")
    @Operation(summary = "获得资产概览统计")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoMaterialSummaryRespVO> getSummary() {
        return success(materialService.getSummary());
    }

}
