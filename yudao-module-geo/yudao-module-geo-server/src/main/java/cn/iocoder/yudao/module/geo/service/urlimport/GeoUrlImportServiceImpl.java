package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportCommitReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobLogMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.urlimport.GeoUrlImportJobMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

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
        return processingService.createAndSubmit(createReqVO);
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
        if (isActive(job)) {
            job = processingService.syncFromAlgorithm(job);
        }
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
        processingService.triggerRetryOrRun(job);
    }

    @Override
    public GeoUrlImportStatusRespVO status(Long id) {
        GeoUrlImportJobDO job = validateExists(id);
        if (isActive(job)) {
            job = processingService.syncFromAlgorithm(job);
        }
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
    public Map<String, Object> commit(Long id, GeoUrlImportCommitReqVO reqVO) {
        return processingService.commit(validateExists(id), reqVO);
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

    private static boolean isActive(GeoUrlImportJobDO job) {
        return job != null && ("queued".equals(job.getStatus()) || "running".equals(job.getStatus()));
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
