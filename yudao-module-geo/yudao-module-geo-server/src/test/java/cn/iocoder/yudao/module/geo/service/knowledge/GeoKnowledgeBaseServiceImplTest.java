package cn.iocoder.yudao.module.geo.service.knowledge;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.aimonitor.api.project.AimonitorProjectApi;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseRefreshRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseRetrieveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseRetrieveRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeChunkDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeChunkMapper;
import cn.iocoder.yudao.module.geo.service.knowledge.algorithm.GeoKnowledgeBaseAlgorithmClient;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportBindSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoKnowledgeBaseServiceImplTest {

    @InjectMocks
    private GeoKnowledgeBaseServiceImpl service;

    @Mock
    private GeoKnowledgeBaseMapper mapper;
    @Mock
    private GeoKnowledgeChunkMapper chunkMapper;
    @Mock
    private GeoEnterpriseKnowledgeMapper enterpriseKnowledgeMapper;
    @Mock
    private GeoUrlImportBindSupport urlImportBindSupport;
    @Mock
    private AimonitorProjectApi aimonitorProjectApi;
    @Mock
    private GeoKnowledgeBaseAlgorithmClient algorithmClient;

    @Test
    void create_persistsLocallyAndChunksWithoutCallingAlgorithm() {
        doAnswer(inv -> {
            GeoKnowledgeBaseDO kb = inv.getArgument(0);
            kb.setId(10L);
            return 1;
        }).when(mapper).insert(any(GeoKnowledgeBaseDO.class));

        GeoKnowledgeBaseSaveReqVO req = new GeoKnowledgeBaseSaveReqVO();
        req.setName("Chiller Guide");
        req.setContent("# Temperature Control\n\nPrecision ±0.1C");
        req.setImportAction("save_and_chunk");

        Long id = service.create(req);

        assertEquals(10L, id);
        verifyNoInteractions(algorithmClient);
        verify(chunkMapper).deleteByKnowledgeBaseId(10L);
        verify(chunkMapper).insert(any(GeoKnowledgeChunkDO.class));
        verify(mapper).updateById(argThat((GeoKnowledgeBaseDO kb) -> kb.getChunkCount() == 1));
    }

    @Test
    void refreshChunks_callsAlgorithmForEmbeddings() {
        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setId(12L);
        kb.setName("KB");
        kb.setContent("# Title\nBody");
        kb.setAlgorithmKnowledgeBaseId(99L);
        when(mapper.selectById(12L)).thenReturn(kb);
        when(algorithmClient.isConfigured()).thenReturn(true);
        when(algorithmClient.refreshChunks(eq(99L), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "chunk_count": 2,
                  "vectorized_count": 2,
                  "embedding_provider": "dashscope",
                  "embedding_model": "text-embedding-v4"
                }
                """));
        when(algorithmClient.getDetail(eq(99L), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "chunks_preview": [
                    { "chunk_index": 0, "chunk_title": "A", "content": "aaa", "embedding_dimensions": 1024 },
                    { "chunk_index": 1, "chunk_title": "B", "content": "bbb", "embedding_dimensions": 1024 }
                  ]
                }
                """));

        GeoKnowledgeBaseRefreshRespVO res = service.refreshChunks(12L);

        assertEquals(2, res.getChunkCount());
        assertEquals(2, res.getVectorizedCount());
        assertEquals("text-embedding-v4", res.getEmbeddingModel());
        verify(chunkMapper, times(2)).insert(any(GeoKnowledgeChunkDO.class));
    }

    @Test
    void retrieve_returnsMappedHits() {
        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setId(15L);
        kb.setName("KB");
        kb.setContent("content");
        kb.setAlgorithmKnowledgeBaseId(105L);
        when(mapper.selectById(15L)).thenReturn(kb);
        when(algorithmClient.retrieve(eq(105L), eq("precision"), eq(5), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "hits": [
                    { "chunk_id": 1, "chunk_title": "Specs", "content": "±0.1C", "score": 0.91 }
                  ]
                }
                """));

        GeoKnowledgeBaseRetrieveReqVO req = new GeoKnowledgeBaseRetrieveReqVO();
        req.setId(15L);
        req.setQuery("precision");
        req.setTopK(5);

        GeoKnowledgeBaseRetrieveRespVO res = service.retrieve(req);

        assertNotNull(res.getHits());
        assertEquals(1, res.getHits().size());
        assertEquals("Specs", res.getHits().get(0).getChunkTitle());
        assertEquals(0.91, res.getHits().get(0).getScore());
    }

    @Test
    void delete_cascadesChunksLocallyWithoutCallingAlgorithm() {
        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setId(20L);
        kb.setAlgorithmKnowledgeBaseId(200L);
        when(mapper.selectById(20L)).thenReturn(kb);

        service.delete(20L);

        verifyNoInteractions(algorithmClient);
        verify(enterpriseKnowledgeMapper).clearPublishedKnowledgeBaseId(20L);
        verify(urlImportBindSupport).clearKnowledgeBaseId(20L);
        verify(chunkMapper).deleteByKnowledgeBaseId(20L);
        verify(mapper).deleteById(20L);
    }

    @Test
    void getSummary_aggregatesPendingVectors() {
        GeoKnowledgeBaseDO kb1 = new GeoKnowledgeBaseDO();
        kb1.setWordCount(100);
        kb1.setChunkCount(4);
        kb1.setVectorizedChunkCount(3);
        GeoKnowledgeBaseDO kb2 = new GeoKnowledgeBaseDO();
        kb2.setWordCount(50);
        kb2.setChunkCount(2);
        kb2.setVectorizedChunkCount(2);
        when(mapper.selectListForSummary(null, null)).thenReturn(List.of(kb1, kb2));

        var summary = service.getSummary(null, null);

        assertEquals(2L, summary.getTotalKnowledge());
        assertEquals(150L, summary.getTotalWords());
        assertEquals(6L, summary.getTotalChunks());
        assertEquals(1L, summary.getPendingVectors());
    }

}
