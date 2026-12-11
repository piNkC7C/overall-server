package cn.iocoder.yudao.module.geo.controller.admin.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRunRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSummaryRespVO;
import cn.iocoder.yudao.module.geo.service.task.GeoTaskService;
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

@Tag(name = "管理后台 - GEO 内容生产任务")
@RestController
@RequestMapping("/geo/task")
@Validated
public class GeoTaskController {

    @Resource
    private GeoTaskService taskService;

    @GetMapping("/summary")
    @Operation(summary = "获得内容生产任务汇总指标")
    @PreAuthorize("@ss.hasPermission('geo:task:query')")
    public CommonResult<GeoTaskSummaryRespVO> getSummary() {
        return success(taskService.getSummary());
    }

    @GetMapping("/page")
    @Operation(summary = "获得内容生产任务分页")
    @PreAuthorize("@ss.hasPermission('geo:task:query')")
    public CommonResult<PageResult<GeoTaskRespVO>> getPage(@Valid GeoTaskPageReqVO pageReqVO) {
        return success(taskService.getPage(pageReqVO));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得内容生产任务精简列表")
    @PreAuthorize("@ss.hasAnyPermissions('geo:task:query', 'geo:article:query')")
    public CommonResult<List<GeoTaskRespVO>> getSimpleList() {
        return success(taskService.getSimpleList());
    }

    @GetMapping("/get")
    @Operation(summary = "获得内容生产任务详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:task:query')")
    public CommonResult<GeoTaskRespVO> get(@RequestParam("id") Long id) {
        return success(taskService.get(id));
    }

    @PostMapping("/create")
    @Operation(summary = "创建内容生产任务")
    @PreAuthorize("@ss.hasPermission('geo:task:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoTaskSaveReqVO reqVO) {
        return success(taskService.create(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容生产任务")
    @PreAuthorize("@ss.hasPermission('geo:task:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoTaskSaveReqVO reqVO) {
        taskService.update(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除内容生产任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:task:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        taskService.delete(id);
        return success(true);
    }

    @PostMapping("/toggle-status")
    @Operation(summary = "切换任务启停状态")
    @Parameter(name = "id", description = "编号", required = true)
    @Parameter(name = "status", description = "目标状态：active/paused")
    @PreAuthorize("@ss.hasPermission('geo:task:update')")
    public CommonResult<GeoTaskRespVO> toggleStatus(@RequestParam("id") Long id,
                                                    @RequestParam(value = "status", required = false) String status) {
        return success(taskService.toggleStatus(id, status));
    }

    @PostMapping("/run-now")
    @Operation(summary = "立即执行一轮生成文章")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:task:run')")
    public CommonResult<GeoTaskRunRespVO> runNow(@RequestParam("id") Long id) {
        return success(taskService.runNow(id));
    }

    @GetMapping("/runs")
    @Operation(summary = "获得任务运行记录列表")
    @Parameter(name = "taskId", description = "任务编号", required = true)
    @Parameter(name = "limit", description = "返回条数")
    @PreAuthorize("@ss.hasPermission('geo:task:query')")
    public CommonResult<List<GeoTaskRunRespVO>> listRuns(@RequestParam("taskId") Long taskId,
                                                         @RequestParam(value = "limit", required = false) Integer limit) {
        return success(taskService.listRuns(taskId, limit));
    }

}
