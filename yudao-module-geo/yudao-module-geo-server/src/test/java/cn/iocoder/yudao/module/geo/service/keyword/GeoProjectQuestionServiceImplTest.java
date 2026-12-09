package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoQuestionPhraseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoQuestionPhraseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoQuestionTemplateMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoProjectQuestionServiceImplTest {

    @InjectMocks
    private GeoProjectQuestionServiceImpl service;

    @Mock
    private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Mock
    private GeoKeywordMapper keywordMapper;
    @Mock
    private GeoQuestionTemplateMapper questionTemplateMapper;
    @Mock
    private GeoQuestionPhraseMapper questionPhraseMapper;
    @Mock
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Mock
    private GeoTitleMapper titleMapper;

    @Test
    void testPreview_variablesAndMissingValidation() {
        GeoKeywordLibraryDO lib = new GeoKeywordLibraryDO();
        lib.setId(10L);
        lib.setName("工业冷水机词库");
        when(keywordLibraryMapper.selectById(10L)).thenReturn(lib);

        GeoKeywordDO kw = new GeoKeywordDO();
        kw.setId(1L);
        kw.setLibraryId(10L);
        kw.setName("工业冷水机");
        when(keywordMapper.selectList(any())).thenReturn(List.of(kw));

        GeoProjectQuestionPreviewReqVO req = new GeoProjectQuestionPreviewReqVO();
        req.setLibraryId(10L);
        req.setTemplateKeys(List.of("definition", "vendor", "comparison"));
        req.setVariables(Map.of("地域", "广东"));

        GeoProjectQuestionPreviewRespVO resp = service.preview(req);
        assertEquals(3, resp.getStats().getTotal());
        assertEquals(2, resp.getStats().getAvailable());
        assertEquals(1, resp.getStats().getInvalid());
        assertEquals("工业冷水机是什么？", resp.getCandidates().get(0).getText());
        assertEquals("广东工业冷水机哪家好？", resp.getCandidates().get(1).getText());
        assertFalse(resp.getCandidates().get(2).isValid());
        assertEquals(List.of("对比对象"), resp.getCandidates().get(2).getMissingVariables());
    }

    @Test
    void testConfirm_createsTitleLibraryInheritingProjectAndWritesQuestions() {
        GeoKeywordLibraryDO kwLib = new GeoKeywordLibraryDO();
        kwLib.setId(10L);
        kwLib.setAimonitorProjectId(25L);
        when(keywordLibraryMapper.selectById(10L)).thenReturn(kwLib);

        doAnswer(inv -> {
            GeoTitleLibraryDO arg = inv.getArgument(0);
            arg.setId(99L);
            return 1;
        }).when(titleLibraryMapper).insert(any(GeoTitleLibraryDO.class));

        GeoProjectQuestionConfirmReqVO.Item item1 = new GeoProjectQuestionConfirmReqVO.Item();
        item1.setTitle("工业冷水机是什么？");
        item1.setKeyword("工业冷水机");
        item1.setTemplateKey("definition");

        GeoProjectQuestionConfirmReqVO req = new GeoProjectQuestionConfirmReqVO();
        req.setLibraryId(10L);
        req.setTitleLibraryName("工业冷水机-项目问题");
        req.setItems(List.of(item1));

        GeoProjectQuestionConfirmRespVO resp = service.confirm(req);
        assertEquals(99L, resp.getTitleLibraryId());
        assertEquals(1, resp.getInserted());

        ArgumentCaptor<GeoTitleLibraryDO> libCaptor = ArgumentCaptor.forClass(GeoTitleLibraryDO.class);
        verify(titleLibraryMapper).insert(libCaptor.capture());
        assertEquals("question_template", libCaptor.getValue().getSource());
        assertEquals(25L, libCaptor.getValue().getAimonitorProjectId());
        assertEquals(10L, libCaptor.getValue().getKeywordLibraryId());

        ArgumentCaptor<GeoTitleDO> titleCaptor = ArgumentCaptor.forClass(GeoTitleDO.class);
        verify(titleMapper).insert(titleCaptor.capture());
        assertEquals(GeoTitleDO.TEMPLATE_TYPE_COMMON_QUESTION, titleCaptor.getValue().getTemplateType());
        assertEquals("definition", titleCaptor.getValue().getTemplateKey());
        assertEquals("工业冷水机", titleCaptor.getValue().getKeyword());
    }

    @Test
    void testConfirm_appendToExistingLibrary_deduplicatesAndUpdatesCount() {
        GeoKeywordLibraryDO kwLib = new GeoKeywordLibraryDO();
        kwLib.setId(10L);
        when(keywordLibraryMapper.selectById(10L)).thenReturn(kwLib);

        GeoTitleLibraryDO existingLib = new GeoTitleLibraryDO();
        existingLib.setId(88L);
        when(titleLibraryMapper.selectById(88L)).thenReturn(existingLib);

        GeoTitleDO existingTitle = new GeoTitleDO();
        existingTitle.setTitle("工业冷水机是什么？");
        when(titleMapper.selectList(any())).thenReturn(List.of(existingTitle));
        when(titleMapper.selectCount(any())).thenReturn(2L);

        GeoProjectQuestionConfirmReqVO.Item dup = new GeoProjectQuestionConfirmReqVO.Item();
        dup.setTitle("工业冷水机是什么？");
        GeoProjectQuestionConfirmReqVO.Item fresh = new GeoProjectQuestionConfirmReqVO.Item();
        fresh.setTitle("工业冷水机怎么选？");
        fresh.setKeyword("工业冷水机");
        fresh.setTemplateKey("selection");

        GeoProjectQuestionConfirmReqVO req = new GeoProjectQuestionConfirmReqVO();
        req.setLibraryId(10L);
        req.setTargetTitleLibraryId(88L);
        req.setItems(List.of(dup, fresh));

        GeoProjectQuestionConfirmRespVO resp = service.confirm(req);
        assertEquals(88L, resp.getTitleLibraryId());
        assertEquals(1, resp.getInserted());
        verify(titleLibraryMapper, never()).insert(any(GeoTitleLibraryDO.class));
        verify(titleLibraryMapper).updateById(any(GeoTitleLibraryDO.class));
    }

    @Test
    void testPreview_phrasesExpandCombinations() {
        GeoKeywordLibraryDO lib = new GeoKeywordLibraryDO();
        lib.setId(10L);
        when(keywordLibraryMapper.selectById(10L)).thenReturn(lib);

        GeoKeywordDO kw = new GeoKeywordDO();
        kw.setId(1L);
        kw.setName("工业冷水机");
        when(keywordMapper.selectList(any())).thenReturn(List.of(kw));

        GeoQuestionPhraseDO p1 = new GeoQuestionPhraseDO();
        p1.setId(101L);
        p1.setType("region");
        p1.setValue("北京");
        GeoQuestionPhraseDO p2 = new GeoQuestionPhraseDO();
        p2.setId(102L);
        p2.setType("region");
        p2.setValue("广东");
        when(questionPhraseMapper.selectBatchIds(any())).thenReturn(List.of(p1, p2));

        GeoProjectQuestionPreviewReqVO req = new GeoProjectQuestionPreviewReqVO();
        req.setLibraryId(10L);
        req.setTemplateKeys(List.of("vendor"));
        req.setPhraseIds(List.of(101L, 102L));

        GeoProjectQuestionPreviewRespVO resp = service.preview(req);
        assertEquals(2, resp.getStats().getAvailable());
        assertEquals("北京工业冷水机哪家好？", resp.getCandidates().get(0).getText());
        assertEquals("广东工业冷水机哪家好？", resp.getCandidates().get(1).getText());
    }

}
