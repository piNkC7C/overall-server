package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobLogDO;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobLogMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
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

}
