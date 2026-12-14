package cn.iocoder.yudao.module.geo.service.task;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRunRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSummaryRespVO;
import jakarta.validation.Valid;

import java.util.List;

public interface GeoTaskService {

    Long create(@Valid GeoTaskSaveReqVO createReqVO);

    void update(@Valid GeoTaskSaveReqVO updateReqVO);

    void delete(Long id);

    GeoTaskRespVO get(Long id);

    PageResult<GeoTaskRespVO> getPage(GeoTaskPageReqVO pageReqVO);

    List<GeoTaskRespVO> getSimpleList();

    GeoTaskSummaryRespVO getSummary();

    GeoTaskRespVO toggleStatus(Long id, String targetStatus);

    /**
     * 立即同步生成一篇文章初稿，返回运行记录（含生成的 draftId，落草稿池）。
     */
    GeoTaskRunRespVO runNow(Long id);

    List<GeoTaskRunRespVO> listRuns(Long taskId, Integer limit);

    /**
     * 定时任务调度：拉取到期的 active 任务各执行一轮。
     */
    int processScheduledTasks(int maxBatch);

}
