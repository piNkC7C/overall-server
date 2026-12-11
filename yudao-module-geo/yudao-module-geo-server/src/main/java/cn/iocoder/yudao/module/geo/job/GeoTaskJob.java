package cn.iocoder.yudao.module.geo.job;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.geo.service.task.GeoTaskService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * GEO 内容生产任务定时调度（XXL，AppName=overall-admin）。
 */
@Component
public class GeoTaskJob {

    @Resource
    private GeoTaskService taskService;

    @XxlJob("geoTaskJob")
    @TenantJob
    public String execute() {
        int count = taskService.processScheduledTasks(5);
        return StrUtil.format("Processed {} scheduled content tasks", count);
    }

}
