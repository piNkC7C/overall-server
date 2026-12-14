package cn.iocoder.yudao.module.geo.service.task;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRunRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDraftDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskRunDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleDraftMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.prompt.GeoPromptMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskRunMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.service.task.algorithm.GeoTaskAlgorithmClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_ARTICLE_LIMIT_REACHED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_TOO_MANY_KNOWLEDGE_BASES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeoTaskServiceImplTest {

    @InjectMocks
    private GeoTaskServiceImpl service;

    @Mock private GeoTaskMapper taskMapper;
    @Mock private GeoTaskRunMapper taskRunMapper;
    @Mock private GeoArticleMapper articleMapper;
    @Mock private GeoArticleDraftMapper draftMapper;
    @Mock private GeoArticleRevisionMapper articleRevisionMapper;
    @Mock private GeoTitleLibraryMapper titleLibraryMapper;
    @Mock private GeoTitleMapper titleMapper;
    @Mock private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Mock private GeoImageLibraryMapper imageLibraryMapper;
    @Mock private GeoImageMapper imageMapper;
    @Mock private GeoAuthorMapper authorMapper;
    @Mock private GeoPromptMapper promptMapper;
    @Mock private GeoTaskAlgorithmClient algorithmClient;

    @Test
    void create_rejectsMoreThanFiveKnowledgeBases() {
        GeoTitleLibraryDO lib = new GeoTitleLibraryDO();
        lib.setId(1L);
        when(titleLibraryMapper.selectById(1L)).thenReturn(lib);

        GeoTaskSaveReqVO req = new GeoTaskSaveReqVO();
        req.setName("Daily SEO Task");
        req.setTitleLibraryId(1L);
        req.setKnowledgeBaseIds(List.of(1L, 2L, 3L, 4L, 5L, 6L));

        ServiceException ex = assertThrows(ServiceException.class, () -> service.create(req));
        assertEquals(TASK_TOO_MANY_KNOWLEDGE_BASES.getCode(), ex.getCode());
    }

    @Test
    void runNow_generatesDraftInPoolAndUpdatesTaskProgress() {
        GeoTaskDO task = new GeoTaskDO();
        task.setId(10L);
        task.setName("Industrial Chiller Series");
        task.setTitleLibraryId(20L);
        task.setArticleLimit(5);
        task.setDraftLimit(5);
        task.setCreatedCount(0);
        task.setTitleCursor(0);
        task.setNeedReview(true);
        task.setPublishIntervalMinutes(60);
        task.setLanguage("en-US");
        task.setStatus(GeoTaskDO.STATUS_PAUSED);
        when(taskMapper.selectById(10L)).thenReturn(task);
        when(draftMapper.selectUnpublishedCountByTask(10L)).thenReturn(0L);

        GeoTitleDO title = new GeoTitleDO();
        title.setId(30L);
        title.setLibraryId(20L);
        title.setTitle("How to Choose an Industrial Chiller");
        title.setKeyword("industrial chiller");
        when(titleMapper.selectList(any())).thenReturn(List.of(title));

        doAnswer(inv -> {
            GeoTaskRunDO r = inv.getArgument(0);
            r.setId(100L);
            return 1;
        }).when(taskRunMapper).insert(any(GeoTaskRunDO.class));

        when(algorithmClient.generateArticle(any(), any())).thenReturn(
                new GeoTaskAlgorithmClient.GenerateResult(
                        "How to Choose an Industrial Chiller",
                        "how-to-choose-industrial-chiller",
                        "Buyer guide",
                        "# Overview\n\nDetailed guide.",
                        "industrial chiller",
                        "Chiller selection guide",
                        "en-US"
                )
        );

        doAnswer(inv -> {
            GeoArticleDraftDO d = inv.getArgument(0);
            d.setId(200L);
            return 1;
        }).when(draftMapper).insert(any(GeoArticleDraftDO.class));

        GeoTaskRunRespVO resp = service.runNow(10L);

        assertEquals(GeoTaskRunDO.STATUS_COMPLETED, resp.getStatus());
        assertEquals(200L, resp.getDraftId());

        ArgumentCaptor<GeoArticleDraftDO> draftCaptor = ArgumentCaptor.forClass(GeoArticleDraftDO.class);
        verify(draftMapper).insert(draftCaptor.capture());
        assertEquals(10L, draftCaptor.getValue().getTaskId());

        ArgumentCaptor<GeoArticleRevisionDO> revCaptor = ArgumentCaptor.forClass(GeoArticleRevisionDO.class);
        verify(articleRevisionMapper).insert(revCaptor.capture());
        assertEquals(200L, revCaptor.getValue().getDraftId());
        assertEquals(GeoArticleRevisionDO.SOURCE_AI_GENERATE, revCaptor.getValue().getSource());
    }

    @Test
    void runNow_rejectsWhenArticleLimitReached() {
        GeoTaskDO task = new GeoTaskDO();
        task.setId(11L);
        task.setCreatedCount(5);
        task.setArticleLimit(5);
        task.setDraftLimit(10);
        when(taskMapper.selectById(11L)).thenReturn(task);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.runNow(11L));
        assertEquals(TASK_ARTICLE_LIMIT_REACHED.getCode(), ex.getCode());
    }

}
