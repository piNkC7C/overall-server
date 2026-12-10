package cn.iocoder.yudao.module.geo.controller.admin.image;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImagePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.service.image.GeoImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 图片")
@RestController
@RequestMapping("/geo/image")
@Validated
public class GeoImageController {

    @Resource
    private GeoImageService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 图片")
    @PreAuthorize("@ss.hasPermission('geo:image:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoImageSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入 GEO 图片（按行，name|url 或 url）")
    @PreAuthorize("@ss.hasPermission('geo:image:create')")
    public CommonResult<Integer> importLines(@Valid @RequestBody GeoImageImportReqVO importReqVO) {
        return success(service.importLines(importReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 图片")
    @PreAuthorize("@ss.hasPermission('geo:image:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoImageSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 图片")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:image:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除GEO 图片")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('geo:image:delete')")
    public CommonResult<Integer> deleteList(@RequestParam("ids") List<Long> ids) {
        return success(service.deleteList(ids));
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 图片")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoImageRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoImageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 图片分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoImageRespVO>> getPage(@Valid GeoImagePageReqVO pageReqVO) {
        PageResult<GeoImageDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoImageRespVO.class));
    }

}
