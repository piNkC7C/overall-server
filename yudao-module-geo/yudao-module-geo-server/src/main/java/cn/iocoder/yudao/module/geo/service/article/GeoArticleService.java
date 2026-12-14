package cn.iocoder.yudao.module.geo.service.article;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleBatchReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleWechatHtmlRespVO;
import jakarta.validation.Valid;

public interface GeoArticleService {

    Long create(@Valid GeoArticleSaveReqVO createReqVO);

    void update(@Valid GeoArticleSaveReqVO updateReqVO);

    GeoArticleRespVO get(Long id);

    PageResult<GeoArticleRespVO> getPage(GeoArticlePageReqVO pageReqVO);

    GeoArticleSummaryRespVO getSummary();

    void moveToTrash(Long id);

    int batchMoveToTrash(@Valid GeoArticleBatchReqVO reqVO);

    void restoreFromTrash(Long id);

    int batchRestoreFromTrash(@Valid GeoArticleBatchReqVO reqVO);

    void forceDelete(Long id);

    int batchForceDelete(@Valid GeoArticleBatchReqVO reqVO);

    int emptyTrash();

    GeoArticleWechatHtmlRespVO exportWechatHtml(Long id);

}
