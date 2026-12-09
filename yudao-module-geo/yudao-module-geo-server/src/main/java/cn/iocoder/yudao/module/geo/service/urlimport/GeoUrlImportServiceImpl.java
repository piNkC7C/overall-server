package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobLogDO;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobLogMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.URL_IMPORT_NOT_EXISTS;

@Service
@Validated
public class GeoUrlImportServiceImpl implements GeoUrlImportService {

    @Resource private GeoUrlImportJobMapper jobMapper;
    @Resource private GeoUrlImportJobLogMapper jobLogMapper;
    @Resource private GeoUrlImportProcessingService processingService;

    @Override
    public Long create(GeoUrlImportJobSaveReqVO createReqVO) {
        processingService.assertAnalysisModelReady();
        String sourceMode = StrUtil.blankToDefault(createReqVO.getSourceMode(), "url");
        Map<String, String> normalized = Map.of("url", "", "host", "");
        if (!"pasted".equals(sourceMode)) {
            normalized = processingService.normalizeInputUrl(createReqVO.getUrl());
        } else if (StrUtil.isBlank(createReqVO.getPastedContent())) {
            // pasted requires content; URL optional
        } else if (StrUtil.isNotBlank(createReqVO.getUrl())) {
            try {
                normalized = processingService.normalizeInputUrl(createReqVO.getUrl());
            } catch (Exception ignored) {
                normalized = Map.of("url", StrUtil.nullToEmpty(createReqVO.getUrl()), "host", "");
            }
        }

        List<String> outputs = createReqVO.getOutputs() == null || createReqVO.getOutputs().isEmpty()
                ? List.of("knowledge", "keywords", "titles")
                : createReqVO.getOutputs();

        GeoUrlImportJobDO job = new GeoUrlImportJobDO();
        job.setSourceMode(sourceMode);
        job.setUrl(StrUtil.nullToEmpty(createReqVO.getUrl()));
        job.setNormalizedUrl(normalized.getOrDefault("url", ""));
        job.setSourceDomain(normalized.getOrDefault("host", ""));
        job.setPastedContent(createReqVO.getPastedContent());
        job.setProjectName(StrUtil.nullToEmpty(createReqVO.getProjectName()));
        job.setSourceLabel(StrUtil.nullToEmpty(createReqVO.getSourceLabel()));
        job.setNotes(StrUtil.nullToEmpty(createReqVO.getNotes()));
        job.setOutputsJson(JSONUtil.toJsonStr(outputs));
        job.setStatus("queued");
        job.setCurrentStep("queued");
        job.setProgressPercent(0);
        Map<String, Object> options = new HashMap<>();
        options.put("project_name", job.getProjectName());
        options.put("source_mode", sourceMode);
        options.put("pasted_content", StrUtil.nullToEmpty(createReqVO.getPastedContent()));
        options.put("source_label", job.getSourceLabel());
        options.put("notes", job.getNotes());
        options.put("outputs", outputs);
        job.setOptionsJson(JSONUtil.toJsonStr(options));
        job.setResultJson("");
        job.setErrorMessage("");
        jobMapper.insert(job);

        GeoUrlImportJobLogDO log = new GeoUrlImportJobLogDO();
        log.setJobId(job.getId());
        log.setStep("queued");
        log.setLevel("info");
        log.setMessage("geoUrlImport.log.jobCreated");
        jobLogMapper.insert(log);
        // 异步执行，避免 HTTP 超时；Scheduler / XXL 也会消费 queued
        Long jobId = job.getId();
        Thread worker = new Thread(() -> {
            try {
                processingService.process(jobMapper.selectById(jobId));
            } catch (Exception ignored) {
                // process 内部已落 failed
            }
        }, "geo-url-import-" + jobId);
        worker.setDaemon(true);
        worker.start();
        return jobId;
    }

    @Override
    public PageResult<GeoUrlImportJobRespVO> getPage(GeoUrlImportJobPageReqVO pageReqVO) {
        PageResult<GeoUrlImportJobDO> page = jobMapper.selectPage(pageReqVO);
        return BeanUtils.toBean(page, GeoUrlImportJobRespVO.class);
    }

    @Override
    public GeoUrlImportSummaryRespVO getSummary() {
        GeoUrlImportSummaryRespVO summary = new GeoUrlImportSummaryRespVO();
        summary.setTotal(jobMapper.selectCount());
        summary.setCompleted(jobMapper.selectCountByStatus("completed"));
        summary.setRunning(jobMapper.selectCountInStatuses(List.of("queued", "running")));
        summary.setFailed(jobMapper.selectCountByStatus("failed"));
        return summary;
    }

    @Override
    public GeoUrlImportJobRespVO get(Long id) {
        GeoUrlImportJobDO job = validateExists(id);
        GeoUrlImportJobRespVO resp = BeanUtils.toBean(job, GeoUrlImportJobRespVO.class);
        resp.setLogs(BeanUtils.toBean(jobLogMapper.selectListByJobId(id), GeoUrlImportJobLogRespVO.class));
        return resp;
    }

    @Override
    public void run(Long id) {
        GeoUrlImportJobDO job = validateExists(id);
        if (GeoUrlImportProcessingServiceImpl.isDemoFrozen(job)) {
            return;
        }
        if (!List.of("queued", "failed").contains(job.getStatus())) {
            return;
        }
        processingService.assertAnalysisModelReady();
        if ("failed".equals(job.getStatus())) {
            job.setStatus("queued");
            job.setCurrentStep("queued");
            job.setProgressPercent(0);
            job.setResultJson("");
            job.setErrorMessage("");
            job.setStartedAt(LocalDateTime.now());
            job.setFinishedAt(null);
            jobMapper.updateById(job);
            GeoUrlImportJobLogDO log = new GeoUrlImportJobLogDO();
            log.setJobId(id);
            log.setStep("queued");
            log.setLevel("info");
            log.setMessage("geoUrlImport.log.retryQueued");
            jobLogMapper.insert(log);
        }
        // 同步执行一小批；批量由 Job/Scheduler 拉 queued
        processingService.process(jobMapper.selectById(id));
    }

    @Override
    public GeoUrlImportStatusRespVO status(Long id) {
        GeoUrlImportJobDO job = validateExists(id);
        GeoUrlImportStatusRespVO vo = new GeoUrlImportStatusRespVO();
        vo.setId(job.getId());
        vo.setStatus(job.getStatus());
        vo.setCurrentStep(job.getCurrentStep());
        vo.setProgressPercent(job.getProgressPercent());
        vo.setErrorMessage(job.getErrorMessage());
        vo.setFinishedAt(job.getFinishedAt());
        vo.setResultReady(StrUtil.isNotBlank(job.getResultJson()) && "completed".equals(job.getStatus()));
        vo.setLogs(BeanUtils.toBean(jobLogMapper.selectListByJobId(id), GeoUrlImportJobLogRespVO.class));
        return vo;
    }

    @Override
    public Map<String, Object> commit(Long id) {
        return processingService.commit(validateExists(id));
    }

    @Override
    public void retry(Long id) {
        run(id);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        jobMapper.deleteById(id);
    }

    @Override
    public boolean isAiModelReady() {
        return processingService.hasReadyAnalysisModel();
    }

    private GeoUrlImportJobDO validateExists(Long id) {
        if (id == null) {
            throw exception(URL_IMPORT_NOT_EXISTS);
        }
        GeoUrlImportJobDO job = jobMapper.selectById(id);
        if (job == null) {
            throw exception(URL_IMPORT_NOT_EXISTS);
        }
        return job;
    }

}
