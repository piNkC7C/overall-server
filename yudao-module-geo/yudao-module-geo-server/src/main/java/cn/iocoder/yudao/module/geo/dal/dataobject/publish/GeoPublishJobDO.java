package cn.iocoder.yudao.module.geo.dal.dataobject.publish;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * GEO 发布任务（一次对外分发执行）。租户共享。
 */
@TableName("geo_publish_job")
@KeySequence("geo_publish_job_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoPublishJobDO extends TenantBaseDO {

    public static final String TRIGGER_ARTICLE = "article_one_click";
    public static final String TRIGGER_MANUAL = "manual";
    public static final String TRIGGER_RETRY = "retry";

    public static final String STATUS_QUEUED = "queued";
    public static final String STATUS_RUNNING = "running";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_FAILED = "failed";

    public static final String STEP_VALIDATE = "validate";
    public static final String STEP_PREPARE = "prepare";
    public static final String STEP_PUBLISH = "publish_targets";
    public static final String STEP_FINALIZE = "finalize";

    @TableId
    private Long id;
    /** 任务名称（展示用） */
    private String name;
    private String triggerType;
    private String status;
    private String currentStep;
    private Integer progressPercent;
    private String errorMessage;
    private String logsJson;
    private Integer articleCount;
    private Integer targetCount;
    private Integer itemCount;
    private Integer successCount;
    private Integer failedCount;
    private LocalDateTime startedTime;
    private LocalDateTime finishedTime;

}
