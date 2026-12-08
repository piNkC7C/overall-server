package cn.iocoder.yudao.module.geo.controller.admin.title;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.service.title.GeoTitleLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 标题库")
@RestController
@RequestMapping("/geo/title-library")
@Validated
public class GeoTitleLibraryController {

    @Resource
    private GeoTitleLibraryService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 标题库")
    @PreAuthorize("@ss.hasPermission('geo:title:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoTitleLibrarySaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 标题库")
    @PreAuthorize("@ss.hasPermission('geo:title:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoTitleLibrarySaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 标题库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:title:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 标题库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoTitleLibraryRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoTitleLibraryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 标题库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoTitleLibraryRespVO>> getPage(@Valid GeoTitleLibraryPageReqVO pageReqVO) {
        PageResult<GeoTitleLibraryDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoTitleLibraryRespVO.class));
    }

}
