package cn.iocoder.yudao.module.geo.controller.admin.knowledge;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBasePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 知识库")
@RestController
@RequestMapping("/geo/knowledge-base")
@Validated
public class GeoKnowledgeBaseController {

    @Resource
    private GeoKnowledgeBaseService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 知识库")
    @PreAuthorize("@ss.hasPermission('geo:knowledge:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoKnowledgeBaseSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 知识库")
    @PreAuthorize("@ss.hasPermission('geo:knowledge:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoKnowledgeBaseSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 知识库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:knowledge:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 知识库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKnowledgeBaseRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoKnowledgeBaseRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 知识库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoKnowledgeBaseRespVO>> getPage(@Valid GeoKnowledgeBasePageReqVO pageReqVO) {
        PageResult<GeoKnowledgeBaseDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoKnowledgeBaseRespVO.class));
    }

    @PostMapping("/refresh-chunks")
    @Operation(summary = "刷新知识库切片")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:knowledge:update')")
    public CommonResult<Boolean> refreshChunks(@RequestParam("id") Long id) {
        service.refreshChunks(id);
        return success(true);
    }

}
