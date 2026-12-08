package cn.iocoder.yudao.module.geo.dal.dataobject.urlimport;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GEO URL 采集日志。注意：表无 updater/deleted 字段习惯简化——仍用 TenantBaseDO 时需表有对应列；本表仅 create_time。 */
@TableName("geo_url_import_job_log")
@KeySequence("geo_url_import_job_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoUrlImportJobLogDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long jobId;
    private String step;
    private String level;
    private String message;

}
