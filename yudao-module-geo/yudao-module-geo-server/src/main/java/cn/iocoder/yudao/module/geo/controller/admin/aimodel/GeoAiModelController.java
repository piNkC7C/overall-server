package cn.iocoder.yudao.module.geo.controller.admin.aimodel;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;
import cn.iocoder.yudao.module.geo.service.aimodel.GeoAiModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO AI 模型")
@RestController
@RequestMapping("/geo/ai-model")
@Validated
public class GeoAiModelController {

    @Resource
    private GeoAiModelService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO AI 模型")
    @PreAuthorize("@ss.hasPermission('geo:ai-model:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoAiModelSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO AI 模型")
    @PreAuthorize("@ss.hasPermission('geo:ai-model:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoAiModelSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO AI 模型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:ai-model:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO AI 模型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoAiModelRespVO> get(@RequestParam("id") Long id) {
        return success(mask(BeanUtils.toBean(service.get(id), GeoAiModelRespVO.class)));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO AI 模型分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoAiModelRespVO>> getPage(@Valid GeoAiModelPageReqVO pageReqVO) {
        PageResult<GeoAiModelDO> pageResult = service.getPage(pageReqVO);
        PageResult<GeoAiModelRespVO> vo = BeanUtils.toBean(pageResult, GeoAiModelRespVO.class);
        vo.getList().forEach(this::mask);
        return success(vo);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得启用中的 AI 模型精简列表")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<java.util.List<GeoAiModelRespVO>> getSimpleList(
            @RequestParam(value = "modelType", required = false) String modelType) {
        java.util.List<GeoAiModelRespVO> list = BeanUtils.toBean(service.getSimpleList(modelType), GeoAiModelRespVO.class);
        list.forEach(this::mask);
        return success(list);
    }

    private GeoAiModelRespVO mask(GeoAiModelRespVO vo) {
        if (vo != null && vo.getApiKey() != null && !vo.getApiKey().isEmpty()) {
            vo.setApiKey("********");
        }
        return vo;
    }

}
