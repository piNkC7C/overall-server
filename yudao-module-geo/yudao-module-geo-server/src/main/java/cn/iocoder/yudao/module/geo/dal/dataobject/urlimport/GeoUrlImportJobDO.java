package cn.iocoder.yudao.module.geo.dal.dataobject.urlimport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/** GEO URL 智能采集任务。租户共享。 */
@TableName("geo_url_import_job")
@KeySequence("geo_url_import_job_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoUrlImportJobDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String sourceMode;
    private String url;
    private String normalizedUrl;
    private String sourceDomain;
    private String pastedContent;
    private String projectName;
    private String sourceLabel;
    private String notes;
    private String outputsJson;
    private String status;
    private String currentStep;
    private Integer progressPercent;
    private String optionsJson;
    private String resultJson;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

}
