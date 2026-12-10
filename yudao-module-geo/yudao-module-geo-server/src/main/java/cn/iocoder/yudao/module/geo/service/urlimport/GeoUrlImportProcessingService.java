package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportCommitReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;

import java.util.Map;

/**
 * URL 智能采集编排（对接 fz-content `/api/v1/url-import`）。
 */
public interface GeoUrlImportProcessingService {

    Map<String, String> normalizeInputUrl(String url);

    /**
     * 调用算法服务创建异步采集任务并落库本地任务记录。
     */
    Long createAndSubmit(GeoUrlImportJobSaveReqVO createReqVO);

    /**
     * 从算法服务同步单个任务的状态、日志与解析结果到本地表。
     */
    GeoUrlImportJobDO syncFromAlgorithm(GeoUrlImportJobDO job);

    /**
     * 触发失败任务断点重试或重新执行。
     */
    void triggerRetryOrRun(GeoUrlImportJobDO job);

    /**
     * 定时任务同步进行中的采集任务状态与结果。
     */
    int processQueuedJobs(int limit);

    /**
     * 确认入库到本系统素材库（知识库 / 关键词库 / 标题库）。
     */
    Map<String, Object> commit(GeoUrlImportJobDO job, GeoUrlImportCommitReqVO reqVO);

}
