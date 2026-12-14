package cn.iocoder.yudao.module.geo.service.article;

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
import jakarta.validation.Valid;

import java.util.List;

public interface GeoArticleService {

    Long create(@Valid GeoArticleSaveReqVO createReqVO);

    void update(@Valid GeoArticleSaveReqVO updateReqVO);

    GeoArticleRespVO get(Long id);

    PageResult<GeoArticleRespVO> getPage(GeoArticlePageReqVO pageReqVO);

    GeoArticleSummaryRespVO getSummary();

    /**
     * 文章修改历史列表（按时间倒序）。
     */
    List<GeoArticleRevisionRespVO> getRevisions(Long articleId);

    /**
     * 恢复到指定修订（覆盖正文并写入 restore 新修订）。
     */
    GeoArticleRespVO restoreRevision(@Valid GeoArticleRestoreRevisionReqVO reqVO);

    /**
     * 任务生成落库后写入首版修订（ai_generate）。
     */
    void recordAiGenerateRevision(Long articleId, String title, String content);

    /**
     * 单篇人工审核（approved / rejected / pending）。
     */
    GeoArticleRespVO review(Long id, @Valid GeoArticleReviewReqVO reqVO);

    /**
     * 批量人工审核。
     */
    int batchReview(@Valid GeoArticleBatchReqVO reqVO);

    /**
     * 移入回收站（单篇）。
     */
    void moveToTrash(Long id);

    /**
     * 批量移入回收站。
     */
    int batchMoveToTrash(@Valid GeoArticleBatchReqVO reqVO);

    /**
     * 从回收站恢复（单篇）。
     */
    void restoreFromTrash(Long id);

    /**
     * 批量恢复。
     */
    int batchRestoreFromTrash(@Valid GeoArticleBatchReqVO reqVO);

    /**
     * 彻底删除回收站内文章（单篇）。
     */
    void forceDelete(Long id);

    /**
     * 批量彻底删除。
     */
    int batchForceDelete(@Valid GeoArticleBatchReqVO reqVO);

    /**
     * 清空当前租户回收站。
     */
    int emptyTrash();

    /**
     * 导出微信公众号富文本 HTML。
     */
    GeoArticleWechatHtmlRespVO exportWechatHtml(Long id);

}
