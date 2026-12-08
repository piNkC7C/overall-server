package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgeRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgeSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.GeoEnterpriseKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 企业知识")
@RestController
@RequestMapping("/geo/enterprise-knowledge")
@Validated
public class GeoEnterpriseKnowledgeController {

    @Resource
    private GeoEnterpriseKnowledgeService service;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 企业知识")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoEnterpriseKnowledgeSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 企业知识")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoEnterpriseKnowledgeSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 企业知识")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 企业知识")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoEnterpriseKnowledgeRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoEnterpriseKnowledgeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 企业知识分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoEnterpriseKnowledgeRespVO>> getPage(@Valid GeoEnterpriseKnowledgePageReqVO pageReqVO) {
        PageResult<GeoEnterpriseKnowledgeDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoEnterpriseKnowledgeRespVO.class));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布企业知识到知识库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<Long> publish(@RequestParam("id") Long id) {
        return success(service.publish(id));
    }

}
