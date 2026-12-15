package cn.iocoder.yudao.module.geo.controller.admin.publish;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.*;
import cn.iocoder.yudao.module.geo.service.publish.GeoPublishJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 发布任务")
@RestController
@RequestMapping("/geo/publish-job")
@Validated
public class GeoPublishJobController {

    @Resource
    private GeoPublishJobService publishJobService;

    @PostMapping("/create")
    @Operation(summary = "创建发布任务（选文 + 发布源快照）")
    @PreAuthorize("@ss.hasPermission('geo:publish-job:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoPublishJobCreateReqVO reqVO) {
        return success(publishJobService.createManual(reqVO));
    }

    @PostMapping("/retry")
    @Operation(summary = "重试失败的发布任务")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('geo:publish-job:retry')")
    public CommonResult<Long> retry(@RequestParam("id") Long id) {
        return success(publishJobService.retry(id));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除发布任务")
    @PreAuthorize("@ss.hasPermission('geo:publish-job:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        publishJobService.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "发布任务详情")
    @PreAuthorize("@ss.hasPermission('geo:publish-job:query')")
    public CommonResult<GeoPublishJobRespVO> get(@RequestParam("id") Long id) {
        return success(publishJobService.get(id));
    }

    @GetMapping("/status")
    @Operation(summary = "发布任务进度")
    @PreAuthorize("@ss.hasPermission('geo:publish-job:query')")
    public CommonResult<GeoPublishJobRespVO> status(@RequestParam("id") Long id) {
        return success(publishJobService.getStatus(id));
    }

    @GetMapping("/page")
    @Operation(summary = "发布任务分页")
    @PreAuthorize("@ss.hasPermission('geo:publish-job:query')")
    public CommonResult<PageResult<GeoPublishJobRespVO>> page(@Valid GeoPublishJobPageReqVO reqVO) {
        return success(publishJobService.getPage(reqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "发布任务汇总")
    @PreAuthorize("@ss.hasPermission('geo:publish-job:query')")
    public CommonResult<GeoPublishJobSummaryRespVO> summary() {
        return success(publishJobService.getSummary());
    }
}
