package cn.iocoder.yudao.module.geo.controller.admin.article;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleBatchReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRestoreRevisionReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleReviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRevisionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleWechatHtmlRespVO;
import cn.iocoder.yudao.module.geo.service.article.GeoArticleService;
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

@Tag(name = "管理后台 - GEO 内容库文章")
@RestController
@RequestMapping("/geo/article")
@Validated
public class GeoArticleController {

    @Resource
    private GeoArticleService articleService;

    @GetMapping("/summary")
    @Operation(summary = "获得内容库汇总指标")
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<GeoArticleSummaryRespVO> getSummary() {
        return success(articleService.getSummary());
    }

    @GetMapping("/page")
    @Operation(summary = "获得文章分页列表")
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<PageResult<GeoArticleRespVO>> getPage(@Valid GeoArticlePageReqVO pageReqVO) {
        return success(articleService.getPage(pageReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得文章详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<GeoArticleRespVO> get(@RequestParam("id") Long id) {
        return success(articleService.get(id));
    }

    @PostMapping("/create")
    @Operation(summary = "手动创建文章")
    @PreAuthorize("@ss.hasPermission('geo:article:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoArticleSaveReqVO reqVO) {
        return success(articleService.create(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新文章")
    @PreAuthorize("@ss.hasPermission('geo:article:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoArticleSaveReqVO reqVO) {
        articleService.update(reqVO);
        return success(true);
    }

    @GetMapping("/revisions")
    @Operation(summary = "获得文章修改历史")
    @Parameter(name = "articleId", description = "文章编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<List<GeoArticleRevisionRespVO>> getRevisions(@RequestParam("articleId") Long articleId) {
        return success(articleService.getRevisions(articleId));
    }

    @PostMapping("/restore-revision")
    @Operation(summary = "恢复到指定修订")
    @PreAuthorize("@ss.hasPermission('geo:article:update')")
    public CommonResult<GeoArticleRespVO> restoreRevision(@Valid @RequestBody GeoArticleRestoreRevisionReqVO reqVO) {
        return success(articleService.restoreRevision(reqVO));
    }

    @PostMapping("/review")
    @Operation(summary = "单篇人工审核（发布到内容库）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:review')")
    public CommonResult<GeoArticleRespVO> review(@RequestParam("id") Long id,
                                                 @Valid @RequestBody GeoArticleReviewReqVO reqVO) {
        return success(articleService.review(id, reqVO));
    }

    @PostMapping("/batch-review")
    @Operation(summary = "批量人工审核")
    @PreAuthorize("@ss.hasPermission('geo:article:review')")
    public CommonResult<Integer> batchReview(@Valid @RequestBody GeoArticleBatchReqVO reqVO) {
        return success(articleService.batchReview(reqVO));
    }

    @PostMapping("/trash")
    @Operation(summary = "移入回收站")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Boolean> moveToTrash(@RequestParam("id") Long id) {
        articleService.moveToTrash(id);
        return success(true);
    }

    @PostMapping("/batch-trash")
    @Operation(summary = "批量移入回收站")
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Integer> batchMoveToTrash(@Valid @RequestBody GeoArticleBatchReqVO reqVO) {
        return success(articleService.batchMoveToTrash(reqVO));
    }

    @PostMapping("/restore")
    @Operation(summary = "从回收站恢复")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Boolean> restoreFromTrash(@RequestParam("id") Long id) {
        articleService.restoreFromTrash(id);
        return success(true);
    }

    @PostMapping("/batch-restore")
    @Operation(summary = "批量从回收站恢复")
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Integer> batchRestoreFromTrash(@Valid @RequestBody GeoArticleBatchReqVO reqVO) {
        return success(articleService.batchRestoreFromTrash(reqVO));
    }

    @DeleteMapping("/force-delete")
    @Operation(summary = "彻底删除回收站文章")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Boolean> forceDelete(@RequestParam("id") Long id) {
        articleService.forceDelete(id);
        return success(true);
    }

    @PostMapping("/batch-force-delete")
    @Operation(summary = "批量彻底删除")
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Integer> batchForceDelete(@Valid @RequestBody GeoArticleBatchReqVO reqVO) {
        return success(articleService.batchForceDelete(reqVO));
    }

    @PostMapping("/empty-trash")
    @Operation(summary = "清空回收站")
    @PreAuthorize("@ss.hasPermission('geo:article:delete')")
    public CommonResult<Integer> emptyTrash() {
        return success(articleService.emptyTrash());
    }

    @PostMapping("/wechat-html")
    @Operation(summary = "导出微信公众号富文本 HTML")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:article:query')")
    public CommonResult<GeoArticleWechatHtmlRespVO> exportWechatHtml(@RequestParam("id") Long id) {
        return success(articleService.exportWechatHtml(id));
    }

}
