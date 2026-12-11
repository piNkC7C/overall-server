package cn.iocoder.yudao.module.geo.controller.admin.prompt;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.prompt.GeoPromptDO;
import cn.iocoder.yudao.module.geo.service.prompt.GeoPromptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 提示词模板中心")
@RestController
@RequestMapping("/geo/prompt")
@Validated
public class GeoPromptController {

    @Resource
    private GeoPromptService service;

    @PostMapping("/create")
    @Operation(summary = "创建 GEO 提示词模板")
    @PreAuthorize("@ss.hasPermission('geo:prompt:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoPromptSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PostMapping("/use-preset")
    @Operation(summary = "选用预设模板（按名称幂等落库并返回编号）")
    @PreAuthorize("@ss.hasPermission('geo:prompt:create')")
    public CommonResult<Long> usePreset(@Valid @RequestBody GeoPromptSaveReqVO presetReqVO) {
        return success(service.usePreset(presetReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新 GEO 提示词模板")
    @PreAuthorize("@ss.hasPermission('geo:prompt:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoPromptSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除 GEO 提示词模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:prompt:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得 GEO 提示词模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoPromptRespVO> get(@RequestParam("id") Long id) {
        GeoPromptDO item = service.get(id);
        GeoPromptRespVO vo = BeanUtils.toBean(item, GeoPromptRespVO.class);
        Map<Long, Long> counts = service.getTaskCountMap(List.of(item.getId()));
        vo.setTaskCount(counts.getOrDefault(item.getId(), 0L));
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得 GEO 提示词模板分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoPromptRespVO>> getPage(@Valid GeoPromptPageReqVO pageReqVO) {
        PageResult<GeoPromptDO> pageResult = service.getPage(pageReqVO);
        List<GeoPromptRespVO> vos = BeanUtils.toBean(pageResult.getList(), GeoPromptRespVO.class);
        if (!vos.isEmpty()) {
            List<Long> ids = vos.stream().map(GeoPromptRespVO::getId).toList();
            Map<Long, Long> counts = service.getTaskCountMap(ids);
            for (GeoPromptRespVO vo : vos) {
                vo.setTaskCount(counts.getOrDefault(vo.getId(), 0L));
            }
        }
        return success(new PageResult<>(vos, pageResult.getTotal()));
    }

    @GetMapping("/preset-usage")
    @Operation(summary = "获得内置提示词模板的引用任务数量映射")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<Map<String, Long>> getPresetUsage() {
        return success(service.getPresetTaskCountMap());
    }

}
