package cn.iocoder.yudao.module.geo.dal.dataobject.publish;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 发布任务明细（文章 × 发布源）。租户共享。
 */
@TableName("geo_publish_job_item")
@KeySequence("geo_publish_job_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoPublishJobItemDO extends TenantBaseDO {

    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_RUNNING = "running";
    public static final String STATUS_SUCCESS = "success";
    public static final String STATUS_FAILED = "failed";

    @TableId
    private Long id;
    private Long jobId;
    private Long articleId;
    private String articleTitle;
    private String targetType;
    private String targetLabel;
    private String platformCode;
    private Long socialAccountId;
    private Long channelId;
    private Long siteId;
    private String status;
    private String remoteUrl;
    private String errorMessage;
    private Integer sort;

}
