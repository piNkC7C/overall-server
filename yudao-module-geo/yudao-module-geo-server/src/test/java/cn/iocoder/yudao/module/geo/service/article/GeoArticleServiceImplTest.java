package cn.iocoder.yudao.module.geo.service.article;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleDraftMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import cn.iocoder.yudao.module.geo.service.task.algorithm.GeoTaskAlgorithmClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_IN_TRASH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeoArticleServiceImplTest {

    @InjectMocks
    private GeoArticleServiceImpl service;

    @Mock private GeoArticleMapper articleMapper;
    @Mock private GeoArticleDraftMapper draftMapper;
    @Mock private GeoTaskMapper taskMapper;
    @Mock private GeoAuthorMapper authorMapper;
    @Mock private GeoTaskAlgorithmClient algorithmClient;

    @Test
    void create_setsManualOriginAndPublished() {
        GeoArticleSaveReqVO req = new GeoArticleSaveReqVO();
        req.setTitle("Manual Article");
        req.setContent("Body");

        Long id = service.create(req);

        ArgumentCaptor<GeoArticleDO> captor = ArgumentCaptor.forClass(GeoArticleDO.class);
        verify(articleMapper).insert(captor.capture());
        GeoArticleDO inserted = captor.getValue();
        assertEquals(GeoArticleDO.ORIGIN_MANUAL, inserted.getContentOrigin());
        assertEquals(GeoArticleDO.STATUS_PUBLISHED, inserted.getStatus());
        assertEquals(null, id); // insert 后 id 由 DB 回填，mock 下为 null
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
    void update_allowsEditOnLibraryArticle() {
        GeoArticleDO existing = new GeoArticleDO();
        existing.setId(7L);
        existing.setContentOrigin(GeoArticleDO.ORIGIN_AI);
        existing.setLanguage("en-US");
        existing.setTrashed(false);
        when(articleMapper.selectById(7L)).thenReturn(existing);

        GeoArticleSaveReqVO req = new GeoArticleSaveReqVO();
        req.setId(7L);
        req.setTitle("Revised Title");
        req.setContent("Revised body");

        service.update(req);

        ArgumentCaptor<GeoArticleDO> captor = ArgumentCaptor.forClass(GeoArticleDO.class);
        verify(articleMapper).updateById(captor.capture());
        assertEquals("Revised Title", captor.getValue().getTitle());
    }

    @Test
    void moveToTrash_unbindsDraftLibraryArticleId() {
        GeoArticleDO existing = new GeoArticleDO();
        existing.setId(11L);
        existing.setTrashed(false);
        existing.setDraftId(88L);
        when(articleMapper.selectById(11L)).thenReturn(existing);
        when(articleMapper.markTrashedAndClearDraft(eq(11L), any())).thenReturn(1);
        when(draftMapper.clearLibraryArticleBind(11L)).thenReturn(1);

        service.moveToTrash(11L);

        verify(articleMapper).markTrashedAndClearDraft(eq(11L), any());
        verify(draftMapper).clearLibraryArticleBind(11L);
    }

    @Test
    void getSummary_countsAiManualAndToday() {
        GeoArticleDO ai = new GeoArticleDO();
        ai.setContentOrigin(GeoArticleDO.ORIGIN_AI);
        ai.setCreateTime(LocalDateTime.now().minusDays(2));
        GeoArticleDO legacyTask = new GeoArticleDO();
        legacyTask.setContentOrigin(GeoArticleDO.ORIGIN_TASK);
        legacyTask.setCreateTime(LocalDateTime.now());
        GeoArticleDO manual = new GeoArticleDO();
        manual.setContentOrigin(GeoArticleDO.ORIGIN_MANUAL);
        manual.setCreateTime(LocalDateTime.now());
        when(articleMapper.selectAllActive()).thenReturn(List.of(ai, legacyTask, manual));
        when(articleMapper.selectCountTrashed()).thenReturn(1L);

        GeoArticleSummaryRespVO vo = service.getSummary();
        assertEquals(3L, vo.getTotal());
        assertEquals(2L, vo.getAiCount());
        assertEquals(1L, vo.getManualCount());
        assertEquals(2L, vo.getTodayCreated());
        assertEquals(1L, vo.getTrashedCount());
    }

}
