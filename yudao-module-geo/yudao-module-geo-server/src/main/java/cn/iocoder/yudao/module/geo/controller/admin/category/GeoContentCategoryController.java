package cn.iocoder.yudao.module.geo.controller.admin.category;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.category.vo.GeoContentCategoryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.category.vo.GeoContentCategorySaveReqVO;
import cn.iocoder.yudao.module.geo.service.category.GeoContentCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 内容分类")
@RestController
@RequestMapping("/geo/content-category")
@Validated
public class GeoContentCategoryController {

    @Resource
    private GeoContentCategoryService categoryService;

    @GetMapping("/list")
    @Operation(summary = "获得内容分类列表")
    @PreAuthorize("@ss.hasAnyPermissions('geo:article:query', 'geo:task:query')")
    public CommonResult<List<GeoContentCategoryRespVO>> getList() {
        return success(BeanUtils.toBean(categoryService.getList(), GeoContentCategoryRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "创建内容分类")
    @PreAuthorize("@ss.hasPermission('geo:article:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoContentCategorySaveReqVO reqVO) {
        return success(categoryService.create(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容分类")
    @PreAuthorize("@ss.hasPermission('geo:article:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoContentCategorySaveReqVO reqVO) {
        categoryService.update(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        categoryService.delete(id);
        return success(true);
    }

}
