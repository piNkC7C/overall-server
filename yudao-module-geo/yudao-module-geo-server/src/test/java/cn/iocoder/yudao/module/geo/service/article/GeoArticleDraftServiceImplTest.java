package cn.iocoder.yudao.module.geo.service.article;

import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDraftDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleDraftMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoArticleDraftServiceImplTest {

    @InjectMocks
    private GeoArticleDraftServiceImpl service;

    @Mock private GeoArticleDraftMapper draftMapper;
    @Mock private GeoArticleMapper articleMapper;
    @Mock private GeoArticleRevisionMapper revisionMapper;
    @Mock private GeoTaskMapper taskMapper;
    @Mock private GeoAuthorMapper authorMapper;
    @Mock private GeoArticleService articleService;

    @Test
    void publishToLibrary_overwritesSameArticleId() {
        GeoArticleDraftDO draft = new GeoArticleDraftDO();
        draft.setId(1L);
        draft.setTitle("T");
        draft.setContent("Body");
        draft.setLibraryArticleId(90L);
        when(draftMapper.selectById(1L)).thenReturn(draft);

        GeoArticleDO article = new GeoArticleDO();
        article.setId(90L);
        article.setTrashed(false);
        article.setLanguage("en-US");
        when(articleMapper.selectById(90L)).thenReturn(article);
        doNothing().when(revisionMapper).clearPublishedFlag(1L);
        when(revisionMapper.selectListByDraftId(1L)).thenReturn(List.of());
        when(articleService.get(90L)).thenReturn(new GeoArticleRespVO());

        service.publishToLibrary(1L);

        verify(articleMapper, times(2)).updateById(any(GeoArticleDO.class));
        verify(articleMapper, never()).insert(any(GeoArticleDO.class));
        verify(revisionMapper, never()).insert(any(GeoArticleRevisionDO.class));
        ArgumentCaptor<GeoArticleDraftDO> draftCaptor = ArgumentCaptor.forClass(GeoArticleDraftDO.class);
        verify(draftMapper).updateById(draftCaptor.capture());
        assertEquals(90L, draftCaptor.getValue().getLibraryArticleId());
    }

    @Test
    void publishToLibrary_whenTargetTrashed_unbindsAndCreatesNew() {
        GeoArticleDraftDO draft = new GeoArticleDraftDO();
        draft.setId(2L);
        draft.setTitle("T2");
        draft.setContent("Body2");
        draft.setLibraryArticleId(91L);
        when(draftMapper.selectById(2L)).thenReturn(draft);

        GeoArticleDO trashed = new GeoArticleDO();
        trashed.setId(91L);
        trashed.setTrashed(true);
        when(articleMapper.selectById(91L)).thenReturn(trashed);
        when(draftMapper.clearLibraryBindByDraftId(2L)).thenReturn(1);
        when(articleMapper.clearDraftId(91L)).thenReturn(1);
        doAnswer(inv -> {
            GeoArticleDO a = inv.getArgument(0);
            a.setId(92L);
            return 1;
        }).when(articleMapper).insert(any(GeoArticleDO.class));
        doNothing().when(revisionMapper).clearPublishedFlag(2L);
        when(revisionMapper.selectListByDraftId(2L)).thenReturn(List.of());
        when(articleService.get(92L)).thenReturn(new GeoArticleRespVO());

        service.publishToLibrary(2L);

        verify(draftMapper).clearLibraryBindByDraftId(2L);
        verify(articleMapper).clearDraftId(91L);
        verify(articleMapper).insert(any(GeoArticleDO.class));
        verify(revisionMapper, never()).insert(any(GeoArticleRevisionDO.class));
        ArgumentCaptor<GeoArticleDraftDO> draftCaptor = ArgumentCaptor.forClass(GeoArticleDraftDO.class);
        verify(draftMapper).updateById(draftCaptor.capture());
        assertEquals(92L, draftCaptor.getValue().getLibraryArticleId());
    }

}
