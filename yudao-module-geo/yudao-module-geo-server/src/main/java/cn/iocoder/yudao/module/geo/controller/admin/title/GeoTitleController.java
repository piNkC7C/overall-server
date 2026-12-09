package cn.iocoder.yudao.module.geo.controller.admin.title;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.service.title.GeoTitleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 标题")
@RestController
@RequestMapping("/geo/title")
@Validated
public class GeoTitleController {

    @Resource
    private GeoTitleService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 标题")
    @PreAuthorize("@ss.hasPermission('geo:title:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoTitleSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入 GEO 标题（按行）")
    @PreAuthorize("@ss.hasPermission('geo:title:create')")
    public CommonResult<Integer> importLines(@Valid @RequestBody GeoTitleImportReqVO importReqVO) {
        return success(service.importLines(importReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 标题")
    @PreAuthorize("@ss.hasPermission('geo:title:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoTitleSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 标题")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:title:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除GEO 标题")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('geo:title:delete')")
    public CommonResult<Boolean> deleteList(@RequestParam("ids") java.util.List<Long> ids) {
        service.deleteList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 标题")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoTitleRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoTitleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 标题分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoTitleRespVO>> getPage(@Valid GeoTitlePageReqVO pageReqVO) {
        PageResult<GeoTitleDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoTitleRespVO.class));
    }

}
