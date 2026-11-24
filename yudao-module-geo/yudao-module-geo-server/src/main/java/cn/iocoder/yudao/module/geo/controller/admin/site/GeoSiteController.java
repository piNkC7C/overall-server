package cn.iocoder.yudao.module.geo.controller.admin.site;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSitePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSiteRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSiteSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.site.GeoSiteDO;
import cn.iocoder.yudao.module.geo.service.site.GeoSiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 站点")
@RestController
@RequestMapping("/geo/site")
@Validated
public class GeoSiteController {

    @Resource
    private GeoSiteService siteService;

    @PostMapping("/create")
    @Operation(summary = "创建站点")
    @PreAuthorize("@ss.hasPermission('geo:site:create')")
    public CommonResult<Long> createSite(@Valid @RequestBody GeoSiteSaveReqVO createReqVO) {
        return success(siteService.createSite(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新站点")
    @PreAuthorize("@ss.hasPermission('geo:site:update')")
    public CommonResult<Boolean> updateSite(@Valid @RequestBody GeoSiteSaveReqVO updateReqVO) {
        siteService.updateSite(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除站点")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:site:delete')")
    public CommonResult<Boolean> deleteSite(@RequestParam("id") Long id) {
        siteService.deleteSite(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得站点")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:site:query')")
    public CommonResult<GeoSiteRespVO> getSite(@RequestParam("id") Long id) {
        GeoSiteDO site = siteService.getSite(id);
        return success(BeanUtils.toBean(site, GeoSiteRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得站点分页")
    @PreAuthorize("@ss.hasPermission('geo:site:query')")
    public CommonResult<PageResult<GeoSiteRespVO>> getSitePage(@Valid GeoSitePageReqVO pageReqVO) {
        PageResult<GeoSiteDO> pageResult = siteService.getSitePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoSiteRespVO.class));
    }

}
