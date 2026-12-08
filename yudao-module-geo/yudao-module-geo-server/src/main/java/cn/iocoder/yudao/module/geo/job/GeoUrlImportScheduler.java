package cn.iocoder.yudao.module.geo.job;

import cn.iocoder.yudao.framework.quartz.config.ConditionalOnXxlJobDisabled;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportProcessingService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 关 XXL 时兜底拉取 queued URL 导入任务。
 */
@Component
@ConditionalOnXxlJobDisabled
@Slf4j
public class GeoUrlImportScheduler {

    @Resource
    private GeoUrlImportProcessingService processingService;

    @Scheduled(cron = "0 */1 * * * ?")
    @TenantJob
    public void execute() {
        int count = processingService.processQueuedJobs(5);
        if (count > 0) {
            log.info("[GeoUrlImportScheduler] processed {} jobs", count);
        }
    }

}
