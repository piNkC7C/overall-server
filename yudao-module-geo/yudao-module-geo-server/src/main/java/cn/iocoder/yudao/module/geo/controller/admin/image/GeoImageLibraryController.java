package cn.iocoder.yudao.module.geo.controller.admin.image;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.service.image.GeoImageLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 图片库")
@RestController
@RequestMapping("/geo/image-library")
@Validated
public class GeoImageLibraryController {

    @Resource
    private GeoImageLibraryService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 图片库")
    @PreAuthorize("@ss.hasPermission('geo:image:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoImageLibrarySaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 图片库")
    @PreAuthorize("@ss.hasPermission('geo:image:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoImageLibrarySaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 图片库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:image:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 图片库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoImageLibraryRespVO> get(@RequestParam("id") Long id) {
        return success(service.getResp(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 图片库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoImageLibraryRespVO>> getPage(@Valid GeoImageLibraryPageReqVO pageReqVO) {
        return success(service.getPageResp(pageReqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得GEO 图片库汇总统计")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoImageLibrarySummaryRespVO> getSummary() {
        return success(service.getSummary());
    }

}
