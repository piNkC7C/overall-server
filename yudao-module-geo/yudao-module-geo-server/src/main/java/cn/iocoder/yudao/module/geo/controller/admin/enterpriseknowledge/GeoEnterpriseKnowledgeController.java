package cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.GeoEnterpriseKnowledgeService;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm.GeoEnterpriseKnowledgeAlgorithmClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 资料整理")
@RestController
@RequestMapping("/geo/enterprise-knowledge")
@Validated
public class GeoEnterpriseKnowledgeController {

    private static final String UPLOADS_PATH_MARKER = "/geo/enterprise-knowledge/uploads/";

    @Resource
    private GeoEnterpriseKnowledgeService service;

    @PostMapping("/create")
    @Operation(summary = "创建 GEO 资料整理项目（轻量）")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoEnterpriseKnowledgeSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PostMapping(value = "/create-project", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传原始文档或文本创建资料整理项目（对接算法生成草稿）")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:create')")
    public CommonResult<Long> createProject(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "runAsync", required = false, defaultValue = "true") Boolean runAsync,
            @RequestParam(value = "files", required = false) List<MultipartFile> files) {
        return success(service.createProject(name, description, content, runAsync, files));
    }

    @PutMapping("/update")
    @Operation(summary = "更新 GEO 资料整理项目")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoEnterpriseKnowledgeSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除 GEO 资料整理项目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得 GEO 资料整理项目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoEnterpriseKnowledgeRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoEnterpriseKnowledgeRespVO.class));
    }

    @GetMapping("/detail")
    @Operation(summary = "获得 GEO 资料整理项目详情（含来源、校验、修订历史）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoEnterpriseKnowledgeDetailRespVO> getDetail(@RequestParam("id") Long id) {
        return success(service.getDetail(id));
    }

    @GetMapping("/status")
    @Operation(summary = "轮询 GEO 资料整理草稿生成状态")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoEnterpriseKnowledgeStatusRespVO> getStatus(@RequestParam("id") Long id) {
        return success(service.getStatus(id));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得 GEO 资料整理统计汇总")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoEnterpriseKnowledgeSummaryRespVO> getSummary() {
        return success(service.getSummary());
    }

    @GetMapping("/page")
    @Operation(summary = "获得 GEO 资料整理项目分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoEnterpriseKnowledgeRespVO>> getPage(@Valid GeoEnterpriseKnowledgePageReqVO pageReqVO) {
        PageResult<GeoEnterpriseKnowledgeDO> pageResult = service.getPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, GeoEnterpriseKnowledgeRespVO.class));
    }

    @PostMapping("/autosave")
    @Operation(summary = "自动保存草稿并生成修订记录")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<GeoEnterpriseKnowledgeAutosaveRespVO> autosave(
            @Valid @RequestBody GeoEnterpriseKnowledgeDraftReqVO reqVO) {
        return success(service.autosave(reqVO));
    }

    @PostMapping("/validate")
    @Operation(summary = "合规与结构校验")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<GeoEnterpriseKnowledgeValidateRespVO> validateDraft(
            @Valid @RequestBody GeoEnterpriseKnowledgeDraftReqVO reqVO) {
        return success(service.validateDraft(reqVO));
    }

    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传草稿编辑器插图")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<GeoEnterpriseKnowledgeImageUploadRespVO> uploadEditorImage(
            @RequestParam("id") Long id,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "alt", required = false) String alt) {
        return success(service.uploadEditorImage(id, image, alt));
    }

    @PostMapping("/restore-revision")
    @Operation(summary = "恢复到历史修订版本")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<GeoEnterpriseKnowledgeDetailRespVO> restoreRevision(
            @Valid @RequestBody GeoEnterpriseKnowledgeRestoreReqVO reqVO) {
        return success(service.restoreRevision(reqVO));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布资料整理项目到正式知识库（旧兼容入口）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<Long> publish(@RequestParam("id") Long id) {
        return success(service.publish(id));
    }

    @PostMapping("/publish-project")
    @Operation(summary = "发布资料整理草稿到正式知识库（再次发布覆盖；原知识库已删则新建并重绑）")
    @PreAuthorize("@ss.hasPermission('geo:enterprise-knowledge:update')")
    public CommonResult<GeoEnterpriseKnowledgePublishRespVO> publishProject(
            @Valid @RequestBody GeoEnterpriseKnowledgePublishReqVO reqVO) {
        return success(service.publishProject(reqVO));
    }

    @GetMapping("/uploads/**")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "代理访问资料整理编辑器插图")
    public ResponseEntity<byte[]> proxyUploadedImage(HttpServletRequest request) {
        String uri = request.getRequestURI();
        int idx = uri.indexOf(UPLOADS_PATH_MARKER);
        if (idx < 0) {
            return ResponseEntity.notFound().build();
        }
        String relativePath = uri.substring(idx + UPLOADS_PATH_MARKER.length());
        if (StrUtil.isBlank(relativePath)) {
            return ResponseEntity.notFound().build();
        }
        GeoEnterpriseKnowledgeAlgorithmClient.BinaryPayload payload = service.fetchUploadedImage(relativePath);
        if (payload == null || payload.bytes() == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(payload.contentType());
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .body(payload.bytes());
    }

}
