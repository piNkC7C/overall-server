package cn.iocoder.yudao.module.geo.service.article;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftBatchReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRestoreRevisionReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRevisionRespVO;
import jakarta.validation.Valid;

import java.util.List;

public interface GeoArticleDraftService {

    GeoArticleDraftRespVO get(Long id);

    PageResult<GeoArticleDraftRespVO> getPage(GeoArticleDraftPageReqVO pageReqVO);

    GeoArticleDraftSummaryRespVO getSummary();

    void update(@Valid GeoArticleDraftSaveReqVO updateReqVO);

    void delete(Long id);

    int batchDelete(@Valid GeoArticleDraftBatchReqVO reqVO);

    /** 按当前草稿最新正文发布到内容库（新建或更新已关联文章） */
    GeoArticleRespVO publishToLibrary(Long id);

    /** 按指定修订正文发布到内容库（只改内容库与「已发布」标签，不改草稿最新正文） */
    GeoArticleRespVO publishRevision(@Valid GeoArticleRestoreRevisionReqVO reqVO);

    int batchPublishToLibrary(@Valid GeoArticleDraftBatchReqVO reqVO);

    List<GeoArticleRevisionRespVO> getRevisions(Long draftId);

    GeoArticleDraftRespVO restoreRevision(@Valid GeoArticleRestoreRevisionReqVO reqVO);

}
