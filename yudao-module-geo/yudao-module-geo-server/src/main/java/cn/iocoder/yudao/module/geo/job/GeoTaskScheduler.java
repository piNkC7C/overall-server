package cn.iocoder.yudao.module.geo.job;

import cn.iocoder.yudao.framework.quartz.config.ConditionalOnXxlJobDisabled;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.geo.service.task.GeoTaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 关 XXL 时兜底调度到期的 GEO 内容生产任务。
 */
@Component
@ConditionalOnXxlJobDisabled
@Slf4j
public class GeoTaskScheduler {

    @Resource
    private GeoTaskService taskService;

    @Scheduled(cron = "0 */1 * * * ?")
    @TenantJob
    public void execute() {
        int count = taskService.processScheduledTasks(5);
        if (count > 0) {
            log.info("[GeoTaskScheduler] processed {} scheduled content tasks", count);
        }
    }

}
