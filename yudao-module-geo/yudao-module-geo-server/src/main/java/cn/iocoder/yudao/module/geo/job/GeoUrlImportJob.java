package cn.iocoder.yudao.module.geo.job;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportProcessingService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * GEO URL 导入队列消费（XXL，AppName=overall-admin）。
 */
@Component
public class GeoUrlImportJob {

    @Resource
    private GeoUrlImportProcessingService processingService;

    @XxlJob("geoUrlImportJob")
    @TenantJob
    public String execute() {
        int count = processingService.processQueuedJobs(5);
        return StrUtil.format("Processed {} queued URL import jobs", count);
    }

}
