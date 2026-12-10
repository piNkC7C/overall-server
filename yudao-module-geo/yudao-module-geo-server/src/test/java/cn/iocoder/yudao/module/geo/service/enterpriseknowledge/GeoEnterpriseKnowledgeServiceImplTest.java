package cn.iocoder.yudao.module.geo.service.enterpriseknowledge;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm.GeoEnterpriseKnowledgeAlgorithmClient;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.IntStream;

import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoEnterpriseKnowledgeServiceImplTest {

    @InjectMocks
    private GeoEnterpriseKnowledgeServiceImpl service;

    @Mock
    private GeoEnterpriseKnowledgeMapper mapper;
    @Mock
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Mock
    private GeoKnowledgeBaseService knowledgeBaseService;
    @Mock
    private GeoEnterpriseKnowledgeAlgorithmClient algorithmClient;

    @Test
    void createProject_requiresSource() {
        ServiceException ex = assertThrows(ServiceException.class,
                () -> service.createProject("Demo", "", "   ", true, List.of()));
        assertEquals(ENTERPRISE_KNOWLEDGE_SOURCE_REQUIRED.getCode(), ex.getCode());
    }

    @Test
    void createProject_rejectsMoreThanTenFiles() {
        List<MultipartFile> files = IntStream.range(0, 11)
                .<MultipartFile>mapToObj(i -> new MockMultipartFile("files", "f" + i + ".txt",
                        "text/plain", "hello".getBytes(StandardCharsets.UTF_8)))
                .toList();
        ServiceException ex = assertThrows(ServiceException.class,
                () -> service.createProject("Demo", "", "", true, files));
        assertEquals(ENTERPRISE_KNOWLEDGE_TOO_MANY_FILES.getCode(), ex.getCode());
    }

    @Test
    void createProject_callsAlgorithmAndInsertsLocalRow() {
        MockMultipartFile doc = new MockMultipartFile("files", "intro.md", "text/markdown",
                "# Acme".getBytes(StandardCharsets.UTF_8));
        when(algorithmClient.createProject(any(), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "id": 77,
                  "name": "Acme Materials",
                  "description": "Brand docs",
                  "status": "queued",
                  "structured_json": {"draft_generation": {"step": "queued", "progress": 8}}
                }
                """));
        doAnswer(inv -> {
            GeoEnterpriseKnowledgeDO entity = inv.getArgument(0);
            entity.setId(101L);
            return 1;
        }).when(mapper).insert(any(GeoEnterpriseKnowledgeDO.class));

        Long id = service.createProject("Acme Materials", "Brand docs", "Manual notes", true, List.of(doc));

        assertEquals(101L, id);
        ArgumentCaptor<GeoEnterpriseKnowledgeDO> captor = ArgumentCaptor.forClass(GeoEnterpriseKnowledgeDO.class);
        verify(mapper).insert(captor.capture());
        GeoEnterpriseKnowledgeDO saved = captor.getValue();
        assertEquals(77L, saved.getAlgorithmProjectId());
        assertEquals("queued", saved.getStatus());
        assertEquals(2, saved.getSourcesCount());
    }

    @Test
    void getDetail_syncsRemoteAndRewritesUploadsUrl() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setName("Acme");
        local.setStatus("queued");
        local.setAlgorithmProjectId(77L);
        when(mapper.selectById(10L)).thenReturn(local);
        when(algorithmClient.getProject(eq(77L), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "project": {
                    "id": 77,
                    "name": "Acme",
                    "status": "reviewing",
                    "draft_content": "# Overview\\n![arch](/uploads/uploads/enterprise-knowledge/77/images/a.png)",
                    "validation_json": [{"section": "Overview", "level": "warning", "message": "Add dates"}],
                    "structured_json": {"draft_generation": {"step": "completed", "progress": 100, "message": "Done"}}
                  },
                  "sources": [{"id": 1, "original_name": "intro.md", "file_type": "markdown", "content": "# Acme", "character_count": 6, "sort_order": 0}],
                  "revisions": [{"id": 2, "summary": "Initial draft", "source": "ai", "created_at": "2026-12-10T10:00:00"}]
                }
                """));

        GeoEnterpriseKnowledgeDetailRespVO detail = service.getDetail(10L);

        assertTrue(detail.getDraftReady());
        assertEquals("reviewing", detail.getProject().getStatus());
        assertTrue(detail.getProject().getDraftContent().contains("/admin-api/geo/enterprise-knowledge/uploads/"));
        assertEquals(1, detail.getSources().size());
        assertEquals(1, detail.getRevisions().size());
        assertEquals(1, detail.getValidationItems().size());
        assertEquals(100, detail.getProgress().getProgress());
    }

    @Test
    void publishProject_publishesRemoteAndCreatesLocalKnowledgeBase() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setName("Acme");
        local.setDescription("Desc");
        local.setStatus("reviewing");
        local.setDraftContent("# Facts\nWe build widgets.");
        local.setAlgorithmProjectId(77L);
        when(mapper.selectById(10L)).thenReturn(local);
        when(algorithmClient.publish(eq(77L), anyString(), any())).thenReturn(JsonUtils.parseTree("""
                {"knowledge_base_id": 55, "chunk_count": 3, "chunk_error": null}
                """));
        doAnswer(inv -> {
            GeoKnowledgeBaseDO kb = inv.getArgument(0);
            kb.setId(200L);
            return 1;
        }).when(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
        GeoKnowledgeBaseDO refreshed = new GeoKnowledgeBaseDO();
        refreshed.setId(200L);
        refreshed.setChunkCount(2);
        when(knowledgeBaseMapper.selectById(200L)).thenReturn(refreshed);

        GeoEnterpriseKnowledgePublishReqVO req = new GeoEnterpriseKnowledgePublishReqVO();
        req.setId(10L);
        req.setContent("# Facts\nWe build widgets.");
        GeoEnterpriseKnowledgePublishRespVO resp = service.publishProject(req);

        assertEquals(200L, resp.getKnowledgeBaseId());
        assertEquals(2, resp.getChunkCount());
        assertEquals("published", local.getStatus());
        assertEquals(200L, local.getPublishedKnowledgeBaseId());
        verify(knowledgeBaseService).refreshChunks(200L);
    }

    @Test
    void uploadEditorImage_rewritesRelativeUrlToProxy() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setAlgorithmProjectId(77L);
        when(mapper.selectById(10L)).thenReturn(local);
        when(algorithmClient.uploadEditorImage(eq(77L), any(), eq("Arch"), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "image": {
                    "url": "/uploads/uploads/enterprise-knowledge/77/images/arch.png",
                    "storage_path": "uploads/enterprise-knowledge/77/images/arch.png",
                    "original_name": "arch.png",
                    "alt": "Arch",
                    "width": 800,
                    "height": 600,
                    "file_size": 12345
                  }
                }
                """));

        MockMultipartFile img = new MockMultipartFile("image", "arch.png", "image/png", new byte[]{1, 2, 3});
        GeoEnterpriseKnowledgeImageUploadRespVO resp = service.uploadEditorImage(10L, img, "Arch");

        assertEquals("/admin-api/geo/enterprise-knowledge/uploads/uploads/enterprise-knowledge/77/images/arch.png",
                resp.getUrl());
        assertEquals("![Arch](/admin-api/geo/enterprise-knowledge/uploads/uploads/enterprise-knowledge/77/images/arch.png)",
                resp.getMarkdown());
    }

}
