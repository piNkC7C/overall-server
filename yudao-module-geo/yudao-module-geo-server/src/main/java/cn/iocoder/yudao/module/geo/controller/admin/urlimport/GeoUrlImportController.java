package cn.iocoder.yudao.module.geo.controller.admin.urlimport;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportCommitReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportStatusRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportSummaryRespVO;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO AI 采集（URL 导入）")
@RestController
@RequestMapping("/geo/url-import")
@Validated
public class GeoUrlImportController {

    @Resource
    private GeoUrlImportService urlImportService;

    @PostMapping("/create")
    @Operation(summary = "创建 URL 导入任务")
    @PreAuthorize("@ss.hasPermission('geo:url-import:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoUrlImportJobSaveReqVO createReqVO) {
        return success(urlImportService.create(createReqVO));
    }

    @GetMapping("/page")
    @Operation(summary = "URL 导入任务分页")
    @PreAuthorize("@ss.hasPermission('geo:url-import:query')")
    public CommonResult<PageResult<GeoUrlImportJobRespVO>> getPage(@Valid GeoUrlImportJobPageReqVO pageReqVO) {
        return success(urlImportService.getPage(pageReqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "URL 导入任务汇总")
    @PreAuthorize("@ss.hasPermission('geo:url-import:query')")
    public CommonResult<GeoUrlImportSummaryRespVO> getSummary() {
        return success(urlImportService.getSummary());
    }

    @GetMapping("/get")
    @Operation(summary = "获得 URL 导入任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:url-import:query')")
    public CommonResult<GeoUrlImportJobRespVO> get(@RequestParam("id") Long id) {
        return success(urlImportService.get(id));
    }

    @PostMapping("/run")
    @Operation(summary = "启动 / 重跑 URL 导入")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:url-import:update')")
    public CommonResult<Boolean> run(@RequestParam("id") Long id) {
        urlImportService.run(id);
        return success(true);
    }

    @GetMapping("/status")
    @Operation(summary = "轮询 URL 导入进度")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:url-import:query')")
    public CommonResult<GeoUrlImportStatusRespVO> status(@RequestParam("id") Long id) {
        return success(urlImportService.status(id));
    }

    @PostMapping("/commit")
    @Operation(summary = "发布资产库（可多次；再次发布覆盖已绑定目标，删目标后解绑再新建）")
    @Parameter(name = "id", description = "编号", required = true)
    @Parameter(name = "aimonitorProjectId", description = "绑定的 AI 监测项目编号（可选）")
    @PreAuthorize("@ss.hasPermission('geo:url-import:update')")
    public CommonResult<Map<String, Object>> commit(
            @RequestParam("id") Long id,
            @RequestParam(value = "aimonitorProjectId", required = false) Long aimonitorProjectId,
            @RequestBody(required = false) GeoUrlImportCommitReqVO reqVO) {
        GeoUrlImportCommitReqVO body = reqVO != null ? reqVO : new GeoUrlImportCommitReqVO();
        if (body.getAimonitorProjectId() == null && aimonitorProjectId != null) {
            body.setAimonitorProjectId(aimonitorProjectId);
        }
        return success(urlImportService.commit(id, body));
    }

    @PostMapping("/retry")
    @Operation(summary = "失败重试")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:url-import:update')")
    public CommonResult<Boolean> retry(@RequestParam("id") Long id) {
        urlImportService.retry(id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除 URL 导入任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:url-import:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        urlImportService.delete(id);
        return success(true);
    }

}
