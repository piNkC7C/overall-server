package cn.iocoder.yudao.module.geo.service.article;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleReviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.category.GeoContentCategoryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import cn.iocoder.yudao.module.geo.service.task.algorithm.GeoTaskAlgorithmClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_IN_TRASH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeoArticleServiceImplTest {

    @InjectMocks
    private GeoArticleServiceImpl service;

    @Mock private GeoArticleMapper articleMapper;
    @Mock private GeoArticleRevisionMapper revisionMapper;
    @Mock private GeoTaskMapper taskMapper;
    @Mock private GeoAuthorMapper authorMapper;
    @Mock private GeoContentCategoryMapper categoryMapper;
    @Mock private GeoTaskAlgorithmClient algorithmClient;

    @Test
    void review_approvesArticleAndKeepsDraftUntilSocialPublishAvailable() {
        GeoArticleDO existing = new GeoArticleDO();
        existing.setId(5L);
        existing.setTitle("Test Article");
        existing.setStatus(GeoArticleDO.STATUS_DRAFT);
        existing.setReviewStatus(GeoArticleDO.REVIEW_PENDING);
        existing.setTrashed(false);

        GeoArticleDO approved = new GeoArticleDO();
        approved.setId(5L);
        approved.setTitle("Test Article");
        approved.setStatus(GeoArticleDO.STATUS_DRAFT);
        approved.setReviewStatus(GeoArticleDO.REVIEW_APPROVED);
        approved.setReviewNote("Looks good");
        approved.setTrashed(false);

        when(articleMapper.selectById(5L)).thenReturn(existing, approved);

        GeoArticleReviewReqVO req = new GeoArticleReviewReqVO();
        req.setReviewStatus(GeoArticleDO.REVIEW_APPROVED);
        req.setReviewNote("Looks good");

        GeoArticleRespVO resp = service.review(5L, req);

        assertEquals(GeoArticleDO.REVIEW_APPROVED, resp.getReviewStatus());
        assertEquals(GeoArticleDO.STATUS_DRAFT, resp.getStatus());
        ArgumentCaptor<GeoArticleDO> captor = ArgumentCaptor.forClass(GeoArticleDO.class);
        verify(articleMapper).updateById(captor.capture());
        assertEquals(GeoArticleDO.REVIEW_APPROVED, captor.getValue().getReviewStatus());
    }

    @Test
    void update_rejectsTrashedArticle() {
        GeoArticleDO trashed = new GeoArticleDO();
        trashed.setId(6L);
        trashed.setTrashed(true);
        when(articleMapper.selectById(6L)).thenReturn(trashed);

        GeoArticleSaveReqVO req = new GeoArticleSaveReqVO();
        req.setId(6L);
        req.setTitle("Updated");
        req.setContent("Body");

        ServiceException ex = assertThrows(ServiceException.class, () -> service.update(req));
        assertEquals(ARTICLE_IN_TRASH.getCode(), ex.getCode());
    }

    @Test
    void update_allowsManualEditOnFinalizedArticleWithoutResettingStatus() {
        GeoArticleDO finalized = new GeoArticleDO();
        finalized.setId(7L);
        finalized.setReviewStatus(GeoArticleDO.REVIEW_APPROVED);
        finalized.setLanguage("en-US");
        finalized.setTrashed(false);
        when(articleMapper.selectById(7L)).thenReturn(finalized);

        GeoArticleSaveReqVO req = new GeoArticleSaveReqVO();
        req.setId(7L);
        req.setTitle("Revised Title");
        req.setContent("Revised body");

        service.update(req);

        ArgumentCaptor<GeoArticleDO> captor = ArgumentCaptor.forClass(GeoArticleDO.class);
        verify(articleMapper).updateById(captor.capture());
        assertEquals("Revised Title", captor.getValue().getTitle());
        assertEquals(null, captor.getValue().getReviewStatus());
    }

}
