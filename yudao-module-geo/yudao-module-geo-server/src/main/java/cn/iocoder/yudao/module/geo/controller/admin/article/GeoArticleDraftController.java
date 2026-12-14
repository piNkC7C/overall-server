package cn.iocoder.yudao.module.geo.controller.admin.article;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftBatchReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRestoreRevisionReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRevisionRespVO;
import cn.iocoder.yudao.module.geo.service.article.GeoArticleDraftService;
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

@Tag(name = "管理后台 - GEO 草稿池")
@RestController
@RequestMapping("/geo/article-draft")
@Validated
public class GeoArticleDraftController {

    @Resource
    private GeoArticleDraftService draftService;

    @GetMapping("/summary")
    @Operation(summary = "获得草稿池汇总指标")
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<GeoArticleDraftSummaryRespVO> getSummary() {
        return success(draftService.getSummary());
    }

    @GetMapping("/page")
    @Operation(summary = "获得草稿分页列表")
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<PageResult<GeoArticleDraftRespVO>> getPage(@Valid GeoArticleDraftPageReqVO pageReqVO) {
        return success(draftService.getPage(pageReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得草稿详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<GeoArticleDraftRespVO> get(@RequestParam("id") Long id) {
        return success(draftService.get(id));
    }

    @PutMapping("/update")
    @Operation(summary = "更新草稿")
    @PreAuthorize("@ss.hasPermission('geo:article:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoArticleDraftSaveReqVO reqVO) {
        draftService.update(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除草稿")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        draftService.delete(id);
        return success(true);
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除草稿")
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Integer> batchDelete(@Valid @RequestBody GeoArticleDraftBatchReqVO reqVO) {
        return success(draftService.batchDelete(reqVO));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布草稿到内容库（再次发布覆盖；原文章进回收站/已删则新建并重绑）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:review')")
    public CommonResult<GeoArticleRespVO> publish(@RequestParam("id") Long id) {
        return success(draftService.publishToLibrary(id));
    }

    @PostMapping("/batch-publish")
    @Operation(summary = "批量发布草稿到内容库")
    @PreAuthorize("@ss.hasPermission('geo:article:review')")
    public CommonResult<Integer> batchPublish(@Valid @RequestBody GeoArticleDraftBatchReqVO reqVO) {
        return success(draftService.batchPublishToLibrary(reqVO));
    }

    @GetMapping("/revisions")
    @Operation(summary = "获得草稿修改历史")
    @Parameter(name = "draftId", description = "草稿编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<List<GeoArticleRevisionRespVO>> getRevisions(@RequestParam("draftId") Long draftId) {
        return success(draftService.getRevisions(draftId));
    }

    @PostMapping("/publish-revision")
    @Operation(summary = "按指定修订发布到内容库（不改草稿最新正文；再次发布覆盖内容库）")
    @PreAuthorize("@ss.hasPermission('geo:article:review')")
    public CommonResult<GeoArticleRespVO> publishRevision(@Valid @RequestBody GeoArticleRestoreRevisionReqVO reqVO) {
        return success(draftService.publishRevision(reqVO));
    }

    @PostMapping("/restore-revision")
    @Operation(summary = "恢复到指定修订")
    @PreAuthorize("@ss.hasPermission('geo:article:update')")
    public CommonResult<GeoArticleDraftRespVO> restoreRevision(@Valid @RequestBody GeoArticleRestoreRevisionReqVO reqVO) {
        return success(draftService.restoreRevision(reqVO));
    }

}
