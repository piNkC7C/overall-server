package cn.iocoder.yudao.module.geo.controller.admin.keyword;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.service.keyword.GeoKeywordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 关键词")
@RestController
@RequestMapping("/geo/keyword")
@Validated
public class GeoKeywordController {

    @Resource
    private GeoKeywordService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 关键词")
    @PreAuthorize("@ss.hasPermission('geo:keyword:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoKeywordSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入 GEO 关键词（按行）")
    @PreAuthorize("@ss.hasPermission('geo:keyword:create')")
    public CommonResult<Integer> importLines(@Valid @RequestBody GeoKeywordImportReqVO importReqVO) {
        return success(service.importLines(importReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 关键词")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoKeywordSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 关键词")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除GEO 关键词")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:delete')")
    public CommonResult<Boolean> deleteList(@RequestParam("ids") java.util.List<Long> ids) {
        service.deleteList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 关键词")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKeywordRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoKeywordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 关键词分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoKeywordRespVO>> getPage(@Valid GeoKeywordPageReqVO pageReqVO) {
        PageResult<GeoKeywordDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoKeywordRespVO.class));
    }

}
