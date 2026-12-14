package cn.iocoder.yudao.module.geo.service.enterpriseknowledge;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeRevisionDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeSourceDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeSourceMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm.GeoEnterpriseKnowledgeAlgorithmClient;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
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
    private GeoEnterpriseKnowledgeSourceMapper sourceMapper;
    @Mock
    private GeoEnterpriseKnowledgeRevisionMapper revisionMapper;
    @Mock
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Mock
    private GeoKnowledgeBaseService knowledgeBaseService;
    @Mock
    private GeoEnterpriseKnowledgeAlgorithmClient algorithmClient;
    @Mock
    private FileApi fileApi;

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
    void createProject_callsAlgorithmAndPersistsLocalSources() {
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
        verify(sourceMapper, times(2)).insert(any(GeoEnterpriseKnowledgeSourceDO.class));
    }

    @Test
    void getDetail_syncsRemoteOnceWhenQueuedAndCachesLocally() {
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
                  "sources": [],
                  "revisions": []
                }
                """));
        when(sourceMapper.selectListByProjectId(10L)).thenReturn(List.of());
        when(revisionMapper.selectListByProjectId(10L)).thenReturn(List.of());

        GeoEnterpriseKnowledgeDetailRespVO detail = service.getDetail(10L);

        assertTrue(detail.getDraftReady());
        assertEquals("reviewing", detail.getProject().getStatus());
        assertTrue(detail.getProject().getDraftContent().contains("/admin-api/geo/enterprise-knowledge/uploads/"));
        assertEquals(1, detail.getValidationItems().size());
        assertEquals(100, detail.getProgress().getProgress());
        verify(revisionMapper).insert(any(GeoEnterpriseKnowledgeRevisionDO.class));
    }

    @Test
    void publishProject_createsLocalKnowledgeBaseWithoutCallingAlgorithm() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setName("Acme");
        local.setDescription("Desc");
        local.setStatus("reviewing");
        local.setDraftContent("# Facts\nWe build widgets.");
        local.setAlgorithmProjectId(77L);
        when(mapper.selectById(10L)).thenReturn(local);
        doNothing().when(revisionMapper).clearPublishedFlag(10L);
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
        req.setAimonitorProjectId(88L);
        GeoEnterpriseKnowledgePublishRespVO resp = service.publishProject(req);

        assertEquals(200L, resp.getKnowledgeBaseId());
        assertEquals(2, resp.getChunkCount());
        assertEquals("published", local.getStatus());
        assertEquals(200L, local.getPublishedKnowledgeBaseId());
        verifyNoInteractions(algorithmClient);
        verify(knowledgeBaseService).refreshChunks(200L);
        ArgumentCaptor<GeoKnowledgeBaseDO> kbCaptor = ArgumentCaptor.forClass(GeoKnowledgeBaseDO.class);
        verify(knowledgeBaseMapper).insert(kbCaptor.capture());
        assertEquals(88L, kbCaptor.getValue().getAimonitorProjectId());
        verify(revisionMapper).clearPublishedFlag(10L);
        // 发布不写修改记录（非内容改动）
        verify(revisionMapper, never()).insert(any(GeoEnterpriseKnowledgeRevisionDO.class));
    }

    @Test
    void publishProject_fromRevisionMarksExistingRevision() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setName("Acme");
        local.setStatus("reviewing");
        local.setDraftContent("# Old");
        local.setPublishedKnowledgeBaseId(200L);
        when(mapper.selectById(10L)).thenReturn(local);

        GeoEnterpriseKnowledgeRevisionDO rev = new GeoEnterpriseKnowledgeRevisionDO();
        rev.setId(55L);
        rev.setProjectId(10L);
        rev.setContent("# Facts from revision");
        rev.setPublishedToLibrary(false);
        when(revisionMapper.selectById(55L)).thenReturn(rev);
        doNothing().when(revisionMapper).clearPublishedFlag(10L);

        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setId(200L);
        GeoKnowledgeBaseDO refreshed = new GeoKnowledgeBaseDO();
        refreshed.setId(200L);
        refreshed.setChunkCount(3);
        when(knowledgeBaseMapper.selectById(200L)).thenReturn(kb, refreshed);

        GeoEnterpriseKnowledgePublishReqVO req = new GeoEnterpriseKnowledgePublishReqVO();
        req.setId(10L);
        req.setRevisionId(55L);
        GeoEnterpriseKnowledgePublishRespVO resp = service.publishProject(req);

        assertEquals(200L, resp.getKnowledgeBaseId());
        assertEquals(3, resp.getChunkCount());
        verify(revisionMapper).clearPublishedFlag(10L);
        ArgumentCaptor<GeoEnterpriseKnowledgeRevisionDO> markCaptor =
                ArgumentCaptor.forClass(GeoEnterpriseKnowledgeRevisionDO.class);
        verify(revisionMapper).updateById(markCaptor.capture());
        assertEquals(55L, markCaptor.getValue().getId());
        assertTrue(Boolean.TRUE.equals(markCaptor.getValue().getPublishedToLibrary()));
        // 按修订发布不改草稿最新正文
        assertEquals("# Old", local.getDraftContent());
        verify(revisionMapper, never()).insert(any(GeoEnterpriseKnowledgeRevisionDO.class));
        verifyNoInteractions(algorithmClient);
    }

    @Test
    void publishProject_whenBoundKbMissing_clearsPointerAndCreatesNew() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setName("Acme");
        local.setStatus("reviewing");
        local.setDraftContent("# Body");
        local.setPublishedKnowledgeBaseId(999L);
        when(mapper.selectById(10L)).thenReturn(local);
        when(knowledgeBaseMapper.selectById(999L)).thenReturn(null);
        doAnswer(inv -> {
            GeoKnowledgeBaseDO kb = inv.getArgument(0);
            kb.setId(301L);
            return 1;
        }).when(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
        GeoKnowledgeBaseDO refreshed = new GeoKnowledgeBaseDO();
        refreshed.setId(301L);
        refreshed.setChunkCount(2);
        when(knowledgeBaseMapper.selectById(301L)).thenReturn(refreshed);
        doNothing().when(revisionMapper).clearPublishedFlag(10L);

        GeoEnterpriseKnowledgePublishReqVO req = new GeoEnterpriseKnowledgePublishReqVO();
        req.setId(10L);
        GeoEnterpriseKnowledgePublishRespVO resp = service.publishProject(req);

        assertEquals(301L, resp.getKnowledgeBaseId());
        assertEquals(Boolean.FALSE, resp.getOverwritten());
        assertEquals(Boolean.TRUE, resp.getReboundAfterMissing());
        assertEquals(301L, local.getPublishedKnowledgeBaseId());
        verify(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
        verify(knowledgeBaseService).refreshChunks(301L);
    }

    @Test
    void publishProject_overwriteExistingKb() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setName("Acme");
        local.setDraftContent("# New");
        local.setPublishedKnowledgeBaseId(200L);
        when(mapper.selectById(10L)).thenReturn(local);
        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setId(200L);
        GeoKnowledgeBaseDO refreshed = new GeoKnowledgeBaseDO();
        refreshed.setId(200L);
        refreshed.setChunkCount(5);
        when(knowledgeBaseMapper.selectById(200L)).thenReturn(kb, refreshed);
        doNothing().when(revisionMapper).clearPublishedFlag(10L);

        GeoEnterpriseKnowledgePublishReqVO req = new GeoEnterpriseKnowledgePublishReqVO();
        req.setId(10L);
        GeoEnterpriseKnowledgePublishRespVO resp = service.publishProject(req);

        assertEquals(200L, resp.getKnowledgeBaseId());
        assertEquals(Boolean.TRUE, resp.getOverwritten());
        assertEquals(Boolean.FALSE, resp.getReboundAfterMissing());
        verify(knowledgeBaseMapper).updateById(any(GeoKnowledgeBaseDO.class));
        verify(knowledgeBaseMapper, never()).insert(any(GeoKnowledgeBaseDO.class));
    }

    @Test
    void uploadEditorImage_storesLocallyViaFileApiWithoutCallingAlgorithm() {
        GeoEnterpriseKnowledgeDO local = new GeoEnterpriseKnowledgeDO();
        local.setId(10L);
        local.setAlgorithmProjectId(77L);
        when(mapper.selectById(10L)).thenReturn(local);
        when(fileApi.createFile(any(), any(), any(), any())).thenReturn("https://cdn.example.com/geo/arch.png");

        MockMultipartFile img = new MockMultipartFile("image", "arch.png", "image/png", new byte[]{1, 2, 3});
        GeoEnterpriseKnowledgeImageUploadRespVO resp = service.uploadEditorImage(10L, img, "Arch");

        assertEquals("https://cdn.example.com/geo/arch.png", resp.getUrl());
        assertEquals("![Arch](https://cdn.example.com/geo/arch.png)", resp.getMarkdown());
        verifyNoInteractions(algorithmClient);
    }

}
