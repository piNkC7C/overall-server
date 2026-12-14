package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportCommitReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobLogDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobLogMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import cn.iocoder.yudao.module.geo.service.urlimport.algorithm.GeoUrlImportAlgorithmClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.URL_IMPORT_PASTED_CONTENT_REQUIRED;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoUrlImportProcessingServiceImplTest {

    @InjectMocks
    private GeoUrlImportProcessingServiceImpl service;

    @Mock
    private GeoUrlImportJobMapper jobMapper;
    @Mock
    private GeoUrlImportJobLogMapper jobLogMapper;
    @Mock
    private GeoUrlImportAlgorithmClient algorithmClient;
    @Mock
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Mock
    private GeoKnowledgeBaseService knowledgeBaseService;
    @Mock
    private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Mock
    private GeoKeywordMapper keywordMapper;
    @Mock
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Mock
    private GeoTitleMapper titleMapper;

    @BeforeEach
    void setUpLocale() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
    }

    @AfterEach
    void resetLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void testCreateAndSubmit_pastedMissingContent_throws() {
        GeoUrlImportJobSaveReqVO req = new GeoUrlImportJobSaveReqVO();
        req.setSourceMode("pasted");
        req.setPastedContent("   ");

        assertServiceException(() -> service.createAndSubmit(req), URL_IMPORT_PASTED_CONTENT_REQUIRED);
        verifyNoInteractions(algorithmClient);
    }

    @Test
    void testCreateAndSubmit_pastedSuccess_storesAlgorithmJobId() {
        GeoUrlImportJobSaveReqVO req = new GeoUrlImportJobSaveReqVO();
        req.setSourceMode("pasted");
        req.setPastedContent("Acme Chiller X200 product brief");
        req.setProjectName("Acme Chiller");
        req.setLanguage("en-US");
        req.setOutputs(List.of("knowledge", "keywords", "titles"));

        when(algorithmClient.createJob(any(), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "id": 42,
                  "status": "queued",
                  "current_step": "queued",
                  "progress_percent": 0,
                  "normalized_url": "",
                  "source_domain": "",
                  "page_title": "Acme Chiller",
                  "error_message": ""
                }
                """));
        doAnswer(inv -> {
            GeoUrlImportJobDO arg = inv.getArgument(0);
            arg.setId(1001L);
            return 1;
        }).when(jobMapper).insert(any(GeoUrlImportJobDO.class));

        Long localId = service.createAndSubmit(req);
        assertEquals(1001L, localId);

        ArgumentCaptor<GeoUrlImportJobDO> captor = ArgumentCaptor.forClass(GeoUrlImportJobDO.class);
        verify(jobMapper).insert(captor.capture());
        GeoUrlImportJobDO inserted = captor.getValue();
        assertTrue(inserted.getOptionsJson().contains("\"algorithm_job_id\":42"));
        assertTrue(inserted.getOptionsJson().contains("\"content_language\":\"en-US\""));
        verify(jobLogMapper, times(1)).insert(any(GeoUrlImportJobLogDO.class));
    }

    @Test
    void testSyncFromAlgorithm_completedFetchesResultAndDeduplicatesLogs() {
        GeoUrlImportJobDO job = new GeoUrlImportJobDO();
        job.setId(1002L);
        job.setTenantId(1L);
        job.setStatus("running");
        job.setCurrentStep("clean");
        job.setProgressPercent(40);
        job.setOptionsJson("{\"algorithm_job_id\":42,\"algorithm_last_log_id\":1}");
        job.setResultJson("");

        when(jobMapper.selectById(1002L)).thenReturn(job);
        when(algorithmClient.getJobStatus(eq(42L), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "id": 42,
                  "status": "completed",
                  "current_step": "preview",
                  "progress_percent": 100,
                  "error_message": "",
                  "result_ready": true,
                  "finished_at": "2026-12-09T07:43:16.854998",
                  "logs": [
                    {"id": 1, "step": "queued", "level": "info", "message": "already synced", "created_at": "2026-12-09T07:43:09"},
                    {"id": 2, "step": "clean", "level": "info", "message": "clean done", "created_at": "2026-12-09T07:43:12"},
                    {"id": 3, "step": "preview", "level": "info", "message": "preview ready", "created_at": "2026-12-09T07:43:16"}
                  ]
                }
                """));
        when(algorithmClient.getJob(eq(42L), any())).thenReturn(JsonUtils.parseTree("""
                {
                  "id": 42,
                  "page_title": "Acme Chiller",
                  "result_json": {
                    "source": {"normalized_url": "", "domain": ""},
                    "page": {"title": "Acme Chiller", "summary": "Short summary"},
                    "analysis": {
                      "library_name": "Acme Chiller",
                      "summary": "AI summary",
                      "knowledge_markdown": "# Acme",
                      "keywords": ["chiller"],
                      "titles": ["Acme Chiller Guide"]
                    },
                    "import": {"status": "preview"}
                  }
                }
                """));

        GeoUrlImportJobDO synced = service.syncFromAlgorithm(job);
        assertEquals("completed", synced.getStatus());
        assertEquals("preview", synced.getCurrentStep());
        assertEquals(100, synced.getProgressPercent());
        assertEquals("Acme Chiller", synced.getProjectName());
        assertTrue(synced.getResultJson().contains("\"knowledge_markdown\":\"# Acme\""));
        assertTrue(synced.getOptionsJson().contains("\"algorithm_last_log_id\":3"));
        // 仅新增 log id 2 和 3，id 1 不重复插入
        verify(jobLogMapper, times(2)).insert(any(GeoUrlImportJobLogDO.class));
        verify(jobMapper).updateById(any(GeoUrlImportJobDO.class));
    }

    @Test
    void commit_firstPublish_writesAssetIds() {
        GeoUrlImportJobDO job = readyJob(null, null, null, 0, "preview");
        doAnswer(inv -> {
            GeoKnowledgeBaseDO kb = inv.getArgument(0);
            kb.setId(501L);
            return 1;
        }).when(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
        doAnswer(inv -> {
            GeoKeywordLibraryDO lib = inv.getArgument(0);
            lib.setId(601L);
            return 1;
        }).when(keywordLibraryMapper).insert(any(GeoKeywordLibraryDO.class));
        doAnswer(inv -> {
            GeoTitleLibraryDO lib = inv.getArgument(0);
            lib.setId(701L);
            return 1;
        }).when(titleLibraryMapper).insert(any(GeoTitleLibraryDO.class));

        Map<String, Object> summary = service.commit(job, new GeoUrlImportCommitReqVO());

        assertEquals(501L, summary.get("knowledge_base_id"));
        assertEquals(601L, summary.get("keyword_library_id"));
        assertEquals(701L, summary.get("title_library_id"));
        assertEquals(Boolean.FALSE, summary.get("overwritten"));
        assertTrue(job.getResultJson().contains("\"knowledge_base_id\":501"));
        verify(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
        verify(knowledgeBaseService).refreshChunks(501L);
    }

    @Test
    void commit_republish_overwritesSameIdsWithoutInsert() {
        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setId(501L);
        GeoKeywordLibraryDO kw = new GeoKeywordLibraryDO();
        kw.setId(601L);
        GeoTitleLibraryDO title = new GeoTitleLibraryDO();
        title.setId(701L);
        when(knowledgeBaseMapper.selectById(501L)).thenReturn(kb);
        when(keywordLibraryMapper.selectById(601L)).thenReturn(kw);
        when(titleLibraryMapper.selectById(701L)).thenReturn(title);

        GeoUrlImportJobDO job = readyJob(501L, 601L, 701L, 1, "imported");
        Map<String, Object> summary = service.commit(job, new GeoUrlImportCommitReqVO());

        assertEquals(501L, summary.get("knowledge_base_id"));
        assertEquals(Boolean.TRUE, summary.get("overwritten"));
        verify(knowledgeBaseMapper, never()).insert(any(GeoKnowledgeBaseDO.class));
        verify(keywordLibraryMapper, never()).insert(any(GeoKeywordLibraryDO.class));
        verify(titleLibraryMapper, never()).insert(any(GeoTitleLibraryDO.class));
        verify(knowledgeBaseMapper).updateById(any(GeoKnowledgeBaseDO.class));
        verify(keywordMapper).delete(any());
        verify(titleMapper).delete(any());
    }

    @Test
    void commit_whenBoundKbDeleted_createsNewAndClearsGhost() {
        when(knowledgeBaseMapper.selectById(501L)).thenReturn(null);
        doAnswer(inv -> {
            GeoKnowledgeBaseDO kb = inv.getArgument(0);
            kb.setId(502L);
            return 1;
        }).when(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
        doAnswer(inv -> {
            GeoKeywordLibraryDO lib = inv.getArgument(0);
            lib.setId(602L);
            return 1;
        }).when(keywordLibraryMapper).insert(any(GeoKeywordLibraryDO.class));
        doAnswer(inv -> {
            GeoTitleLibraryDO lib = inv.getArgument(0);
            lib.setId(702L);
            return 1;
        }).when(titleLibraryMapper).insert(any(GeoTitleLibraryDO.class));

        GeoUrlImportJobDO job = readyJob(501L, null, null, 1, "imported");
        Map<String, Object> summary = service.commit(job, new GeoUrlImportCommitReqVO());

        assertEquals(502L, summary.get("knowledge_base_id"));
        assertEquals(Boolean.TRUE, summary.get("rebound_after_missing"));
        verify(knowledgeBaseMapper).insert(any(GeoKnowledgeBaseDO.class));
    }

    private static GeoUrlImportJobDO readyJob(Long kbId, Long kwId, Long titleId, int commitCount, String importStatus) {
        GeoUrlImportJobDO job = new GeoUrlImportJobDO();
        job.setId(2001L);
        job.setProjectName("Acme");
        job.setSourceMode("url");
        job.setNormalizedUrl("https://example.com");
        job.setOutputsJson("[\"knowledge\",\"keywords\",\"titles\"]");
        job.setOptionsJson("{\"outputs\":[\"knowledge\",\"keywords\",\"titles\"]}");
        StringBuilder importJson = new StringBuilder("{\"status\":\"")
                .append(importStatus).append("\",\"commit_count\":").append(commitCount);
        if (kbId != null) {
            importJson.append(",\"knowledge_base_id\":").append(kbId);
        }
        if (kwId != null) {
            importJson.append(",\"keyword_library_id\":").append(kwId);
        }
        if (titleId != null) {
            importJson.append(",\"title_library_id\":").append(titleId);
        }
        importJson.append('}');
        job.setResultJson("""
                {
                  "analysis": {
                    "knowledge_markdown": "# Acme",
                    "keywords": ["chiller"],
                    "titles": ["Acme Guide"]
                  },
                  "import": %s
                }
                """.formatted(importJson));
        return job;
    }

}
