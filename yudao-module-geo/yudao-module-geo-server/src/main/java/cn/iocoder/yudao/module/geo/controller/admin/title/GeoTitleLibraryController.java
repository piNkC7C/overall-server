package cn.iocoder.yudao.module.geo.controller.admin.title;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.service.title.GeoTitleLibraryService;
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
        return success(service.getResp(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 标题库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoTitleLibraryRespVO>> getPage(@Valid GeoTitleLibraryPageReqVO pageReqVO) {
        return success(service.getRespPage(pageReqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得GEO 标题库指标汇总")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoTitleLibrarySummaryRespVO> getSummary(
            @RequestParam(value = "aimonitorProjectId", required = false) Long aimonitorProjectId,
            @RequestParam(value = "name", required = false) String name) {
        return success(service.getSummary(aimonitorProjectId, name));
    }

    @GetMapping("/project-options")
    @Operation(summary = "远程搜索可绑定的 GEO 项目（AI 监测项目）")
    @Parameter(name = "keyword", description = "搜索关键词（项目名/品牌名）")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<List<GeoProjectOptionRespVO>> getProjectOptions(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return success(service.getProjectOptions(keyword));
    }

}
