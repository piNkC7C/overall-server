package cn.iocoder.yudao.module.geo.controller.admin.keyword;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.service.keyword.GeoKeywordLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 关键词库")
@RestController
@RequestMapping("/geo/keyword-library")
@Validated
public class GeoKeywordLibraryController {

    @Resource
    private GeoKeywordLibraryService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 关键词库")
    @PreAuthorize("@ss.hasPermission('geo:keyword:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoKeywordLibrarySaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 关键词库")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoKeywordLibrarySaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 关键词库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 关键词库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKeywordLibraryRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoKeywordLibraryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 关键词库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoKeywordLibraryRespVO>> getPage(@Valid GeoKeywordLibraryPageReqVO pageReqVO) {
        PageResult<GeoKeywordLibraryDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoKeywordLibraryRespVO.class));
    }

}
