package cn.iocoder.yudao.module.geo.controller.admin.knowledge;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.*;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 知识库")
@RestController
@RequestMapping("/geo/knowledge-base")
@Validated
public class GeoKnowledgeBaseController {

    @Resource
    private GeoKnowledgeBaseService service;

    @PostMapping("/create")
    @Operation(summary = "创建 GEO 知识库")
    @PreAuthorize("@ss.hasPermission('geo:knowledge:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoKnowledgeBaseSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传文档或手动正文创建 GEO 知识库")
    @PreAuthorize("@ss.hasPermission('geo:knowledge:create')")
    public CommonResult<Long> upload(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "aimonitorProjectId", required = false) Long aimonitorProjectId,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "importAction", required = false) String importAction,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return success(service.uploadCreate(name, description, aimonitorProjectId, content, importAction, files));
    }

    @PutMapping("/update")
    @Operation(summary = "更新 GEO 知识库")
    @PreAuthorize("@ss.hasPermission('geo:knowledge:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoKnowledgeBaseSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除 GEO 知识库（同步解绑资料整理发布指针与 AI 采集绑定）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:knowledge:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得 GEO 知识库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKnowledgeBaseRespVO> get(@RequestParam("id") Long id) {
        return success(service.getResp(id));
    }

    @GetMapping("/detail")
    @Operation(summary = "获得 GEO 知识库详情（含切片预览）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKnowledgeBaseDetailRespVO> getDetail(@RequestParam("id") Long id) {
        return success(service.getDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得 GEO 知识库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoKnowledgeBaseRespVO>> getPage(@Valid GeoKnowledgeBasePageReqVO pageReqVO) {
        return success(service.getRespPage(pageReqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得 GEO 知识库指标汇总")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKnowledgeBaseSummaryRespVO> getSummary(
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

    @PostMapping("/refresh-chunks")
    @Operation(summary = "更新知识库切片与向量")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:knowledge:update')")
    public CommonResult<GeoKnowledgeBaseRefreshRespVO> refreshChunks(@RequestParam("id") Long id) {
        return success(service.refreshChunks(id));
    }

    @PostMapping("/retrieve")
    @Operation(summary = "知识库语义检索召回测试")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKnowledgeBaseRetrieveRespVO> retrieve(@Valid @RequestBody GeoKnowledgeBaseRetrieveReqVO reqVO) {
        return success(service.retrieve(reqVO));
    }

}
