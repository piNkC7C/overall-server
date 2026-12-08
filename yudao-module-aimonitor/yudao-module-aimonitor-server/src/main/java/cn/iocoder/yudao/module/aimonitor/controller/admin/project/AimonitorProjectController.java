package cn.iocoder.yudao.module.aimonitor.controller.admin.project;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectCreateReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectPageReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectRespVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectUpdateReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorPreflightReqVO;
import cn.iocoder.yudao.module.aimonitor.dal.dataobject.project.AimonitorProjectDO;
import cn.iocoder.yudao.module.aimonitor.service.project.AimonitorProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - AI 监测项目")
@RestController
@RequestMapping("/aimonitor/project")
@Validated
public class AimonitorProjectController {

    @Resource
    private AimonitorProjectService projectService;

    @PostMapping("/create")
    @Operation(summary = "创建监测项目（同步创建算法项目）")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:create')")
    public CommonResult<Long> createProject(@Valid @RequestBody AimonitorProjectCreateReqVO createReqVO) {
        return success(projectService.createProject(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新监测项目")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:update')")
    public CommonResult<Boolean> updateProject(@Valid @RequestBody AimonitorProjectUpdateReqVO updateReqVO) {
        projectService.updateProject(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除监测项目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('aimonitor:project:delete')")
    public CommonResult<Boolean> deleteProject(@RequestParam("id") Long id) {
        projectService.deleteProject(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得监测项目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<AimonitorProjectRespVO> getProject(@RequestParam("id") Long id) {
        AimonitorProjectDO project = projectService.getProject(id);
        return success(BeanUtils.toBean(project, AimonitorProjectRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得监测项目分页")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<PageResult<AimonitorProjectRespVO>> getProjectPage(@Valid AimonitorProjectPageReqVO pageReqVO) {
        PageResult<AimonitorProjectDO> pageResult = projectService.getProjectPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AimonitorProjectRespVO.class));
    }

    @GetMapping("/summary")
    @Operation(summary = "监测项目组合摘要（本人可见）")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<List<Object>> getProjectSummary(
            @RequestParam(value = "limit", required = false) Integer limit) {
        return success(projectService.getProjectSummary(limit));
    }

    @PostMapping("/preflight")
    @Operation(summary = "品牌预检")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:create')")
    public CommonResult<Object> preflight(@Valid @RequestBody AimonitorPreflightReqVO reqVO) {
        return success(toJson(projectService.preflight(reqVO)));
    }

    @GetMapping("/{id}/overview")
    @Operation(summary = "工作台总览")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<Object> getOverview(@PathVariable("id") Long id) {
        return success(toJson(projectService.getOverview(id)));
    }

    @GetMapping("/{id}/scans")
    @Operation(summary = "扫描历史")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<Object> listScans(@PathVariable("id") Long id,
                                          @RequestParam(value = "limit", required = false) Integer limit) {
        return success(toJson(projectService.listScans(id, limit)));
    }

    @PostMapping("/{id}/scans")
    @Operation(summary = "发起扫描")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:update')")
    public CommonResult<Object> createScan(@PathVariable("id") Long id,
                                           @RequestBody(required = false) Map<String, Object> body) {
        return success(toJson(projectService.createScan(id, body != null ? body : Map.of())));
    }

    @GetMapping("/{id}/scans/{scanId}")
    @Operation(summary = "单次监测全量数据")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<Object> getScan(@PathVariable("id") Long id,
                                        @PathVariable("scanId") String scanId) {
        return success(toJson(projectService.getScan(id, scanId)));
    }

    @GetMapping("/{id}/scans/{scanId}/report")
    @Operation(summary = "六维诊断报告")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<Object> getReport(@PathVariable("id") Long id,
                                          @PathVariable("scanId") String scanId) {
        return success(toJson(projectService.getReport(id, scanId)));
    }

    @GetMapping("/{id}/schedule")
    @Operation(summary = "获得定时监测配置")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<Object> getSchedule(@PathVariable("id") Long id) {
        return success(toJson(projectService.getSchedule(id)));
    }

    @PutMapping("/{id}/schedule")
    @Operation(summary = "更新定时监测配置")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:update')")
    public CommonResult<Object> putSchedule(@PathVariable("id") Long id,
                                            @RequestBody Map<String, Object> body) {
        return success(toJson(projectService.putSchedule(id, body)));
    }

    @GetMapping("/{id}/panels")
    @Operation(summary = "问题集版本列表")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:query')")
    public CommonResult<Object> listPanels(@PathVariable("id") Long id) {
        return success(toJson(projectService.listPanels(id)));
    }

    @PostMapping("/{id}/questions/generate")
    @Operation(summary = "生成并激活监测问题集")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:update')")
    public CommonResult<Object> generateQuestions(@PathVariable("id") Long id,
                                                  @RequestBody(required = false) Map<String, Object> body) {
        return success(toJson(projectService.generateQuestions(id, body != null ? body : Map.of())));
    }

    @PutMapping("/{id}/panels/active")
    @Operation(summary = "保存并激活自定义问题集")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:update')")
    public CommonResult<Object> saveActivePanel(@PathVariable("id") Long id,
                                                @RequestBody Map<String, Object> body) {
        return success(toJson(projectService.saveActivePanel(id, body)));
    }

    @PostMapping("/{id}/facts/refresh")
    @Operation(summary = "刷新品牌事实底稿")
    @PreAuthorize("@ss.hasPermission('aimonitor:project:update')")
    public CommonResult<Object> refreshFacts(@PathVariable("id") Long id) {
        return success(toJson(projectService.refreshFacts(id)));
    }

    /** JsonNode → Map/List，便于统一 CommonResult 序列化 */
    private static Object toJson(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        return JsonUtils.parseObject(node.toString(), Object.class);
    }

}
