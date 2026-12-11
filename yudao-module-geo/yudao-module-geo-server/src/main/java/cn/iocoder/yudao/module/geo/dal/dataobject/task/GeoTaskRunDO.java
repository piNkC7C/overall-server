package cn.iocoder.yudao.module.geo.dal.dataobject.task;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * GEO 内容生产任务运行记录。租户共享资源。
 */
@TableName("geo_task_run")
@KeySequence("geo_task_run_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoTaskRunDO extends TenantBaseDO {

    public static final String STATUS_RUNNING = "running";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_FAILED = "failed";

    @TableId
    private Long id;
    /** 任务编号 */
    private Long taskId;
    /** 运行状态：running / completed / failed */
    private String status;
    /** 本次使用的标题编号 */
    private Long titleId;
    /** 本次使用的标题文案 */
    private String titleText;
    /** 生成的文章编号 */
    private Long articleId;
    /** 执行耗时（毫秒） */
    private Long durationMs;
    /** 错误信息 */
    private String errorMessage;
    /** 开始时间 */
    private LocalDateTime startedAt;
    /** 结束时间 */
    private LocalDateTime finishedAt;

}
