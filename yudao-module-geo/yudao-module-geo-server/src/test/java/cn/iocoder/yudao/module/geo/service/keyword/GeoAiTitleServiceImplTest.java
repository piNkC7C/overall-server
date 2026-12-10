package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.service.keyword.algorithm.GeoAiTitleAlgorithmClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoAiTitleServiceImplTest {

    @InjectMocks
    private GeoAiTitleServiceImpl service;

    @Mock
    private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Mock
    private GeoKeywordMapper keywordMapper;
    @Mock
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Mock
    private GeoTitleMapper titleMapper;
    @Mock
    private GeoAiTitleAlgorithmClient algorithmClient;

    @Test
    void preview_callsAlgorithmAndMarksDuplicates() {
        GeoKeywordLibraryDO library = new GeoKeywordLibraryDO();
        library.setId(10L);
        library.setName("工业冷水机词库");
        when(keywordLibraryMapper.selectById(10L)).thenReturn(library);

        GeoKeywordDO kw1 = new GeoKeywordDO();
        kw1.setId(101L);
        kw1.setLibraryId(10L);
        kw1.setName("工业冷水机");
        when(keywordMapper.selectByIds(any())).thenReturn(List.of(kw1));

        GeoTitleDO sourceQuestion = new GeoTitleDO();
        sourceQuestion.setId(501L);
        sourceQuestion.setTitle("工业冷水机哪家好？");
        when(titleMapper.selectById(501L)).thenReturn(sourceQuestion);

        when(algorithmClient.previewAiTitles(any(), any())).thenReturn(new GeoAiTitleAlgorithmClient.PreviewResult(
                "zh-CN",
                false,
                List.of(
                        new GeoAiTitleAlgorithmClient.PreviewCandidate("2026工业冷水机选型指南", "工业冷水机"),
                        new GeoAiTitleAlgorithmClient.PreviewCandidate("2026工业冷水机选型指南", "工业冷水机"),
                        new GeoAiTitleAlgorithmClient.PreviewCandidate("   ", "工业冷水机")
                )
        ));

        GeoAiTitlePreviewReqVO req = new GeoAiTitlePreviewReqVO();
        req.setLibraryId(10L);
        req.setKeywordIds(List.of(101L));
        req.setTitleCount(10);
        req.setTitleStyle("seo");
        req.setCustomPrompt("面向制造业采购");
        req.setQuestionTitleId(501L);
        req.setLanguage("zh-CN");

        GeoAiTitlePreviewRespVO resp = service.preview(req);

        assertEquals(10L, resp.getLibraryId());
        assertEquals("zh-CN", resp.getLanguage());
        assertFalse(resp.getFallbackUsed());
        assertEquals(3, resp.getStats().getTotal());
        assertEquals(1, resp.getStats().getAvailable());
        assertEquals(1, resp.getStats().getDuplicates());
        assertEquals(1, resp.getStats().getInvalid());

        ArgumentCaptor<GeoAiTitleAlgorithmClient.PreviewRequest> captor =
                ArgumentCaptor.forClass(GeoAiTitleAlgorithmClient.PreviewRequest.class);
        verify(algorithmClient).previewAiTitles(captor.capture(), any());
        assertTrue(captor.getValue().customPrompt().contains("工业冷水机哪家好？"));
        assertTrue(captor.getValue().customPrompt().contains("面向制造业采购"));
    }

    @Test
    void confirm_createsNewTitleLibraryInheritingProjectAndMarksAiGenerated() {
        GeoKeywordLibraryDO keywordLibrary = new GeoKeywordLibraryDO();
        keywordLibrary.setId(10L);
        keywordLibrary.setName("工业冷水机词库");
        keywordLibrary.setAimonitorProjectId(99L);
        when(keywordLibraryMapper.selectById(10L)).thenReturn(keywordLibrary);

        doAnswer(inv -> {
            GeoTitleLibraryDO lib = inv.getArgument(0);
            lib.setId(88L);
            return 1;
        }).when(titleLibraryMapper).insert(any(GeoTitleLibraryDO.class));
        when(titleMapper.selectCount(any())).thenReturn(2L);

        GeoAiTitleConfirmReqVO.Item item1 = new GeoAiTitleConfirmReqVO.Item();
        item1.setTitle("2026工业冷水机选型指南");
        item1.setKeyword("工业冷水机");
        GeoAiTitleConfirmReqVO.Item item2 = new GeoAiTitleConfirmReqVO.Item();
        item2.setTitle("2026工业冷水机选型指南");
        item2.setKeyword("工业冷水机");
        GeoAiTitleConfirmReqVO.Item item3 = new GeoAiTitleConfirmReqVO.Item();
        item3.setTitle("工业冷水机厂家对比分析");
        item3.setKeyword("工业冷水机");

        GeoAiTitleConfirmReqVO req = new GeoAiTitleConfirmReqVO();
        req.setLibraryId(10L);
        req.setTitleLibraryName("工业冷水机-AI标题");
        req.setItems(List.of(item1, item2, item3));

        GeoAiTitleConfirmRespVO resp = service.confirm(req);

        assertEquals(88L, resp.getTitleLibraryId());
        assertEquals(2, resp.getInsertedCount());
        assertEquals(1, resp.getSkippedCount());
        assertEquals(2, resp.getTotalTitles());

        ArgumentCaptor<GeoTitleLibraryDO> libCaptor = ArgumentCaptor.forClass(GeoTitleLibraryDO.class);
        verify(titleLibraryMapper).insert(libCaptor.capture());
        assertEquals(99L, libCaptor.getValue().getAimonitorProjectId());
        assertEquals(10L, libCaptor.getValue().getKeywordLibraryId());
        assertTrue(Boolean.TRUE.equals(libCaptor.getValue().getIsAiGenerated()));
        assertEquals("ai_generated", libCaptor.getValue().getSource());

        ArgumentCaptor<GeoTitleDO> titleCaptor = ArgumentCaptor.forClass(GeoTitleDO.class);
        verify(titleMapper, times(2)).insert(titleCaptor.capture());
        for (GeoTitleDO inserted : titleCaptor.getAllValues()) {
            assertTrue(Boolean.TRUE.equals(inserted.getIsAiGenerated()));
            assertNull(inserted.getTemplateType());
        }
    }

}
