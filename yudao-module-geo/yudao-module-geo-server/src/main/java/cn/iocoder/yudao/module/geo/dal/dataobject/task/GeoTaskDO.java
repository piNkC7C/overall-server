package cn.iocoder.yudao.module.geo.dal.dataobject.task;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * GEO 内容生产任务。租户共享资源：同租户有菜单权限的用户均可读写；不按 creator 裁列表。
 */
@TableName("geo_task")
@KeySequence("geo_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class GeoTaskDO extends TenantBaseDO {

    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_PAUSED = "paused";

    @TableId
    private Long id;
    /** 任务名称 */
    private String name;
    /** 关联 AI 监测项目编号 */
    private Long aimonitorProjectId;
    /** 标题库编号 */
    private Long titleLibraryId;
    /** 关联知识库编号列表（逗号分隔，最多5个） */
    private String knowledgeBaseIds;
    /** 图片库编号（可选） */
    private Long imageLibraryId;
    /** 每篇配图数量（0-5） */
    private Integer imageCount;
    /** 作者编号（可选） */
    private Long authorId;
    /** 内容分类编号（可选） */
    private Long categoryId;
    /** 引用的提示词模板编号（可选） */
    private Long promptId;
    /** 引用的内置提示词模板键（可选） */
    private String promptPresetKey;
    /** 提示词模板正文 */
    private String promptTemplate;
    /** 系统提示词 */
    private String systemPrompt;
    /** 目标生成语言 */
    private String language;
    /** 生成后是否需要人工审核 */
    private Boolean needReview;
    /** 自动生产间隔（分钟） */
    private Integer publishIntervalMinutes;
    /** 文章总数上限 */
    private Integer articleLimit;
    /** 草稿池上限 */
    private Integer draftLimit;
    /** 标题用尽后是否循环 */
    private Boolean isLoop;
    /** 状态：active / paused */
    private String status;
    /** 已生成文章数 */
    private Integer createdCount;
    /** 标题消费游标 */
    private Integer titleCursor;
    /** 最近运行时间 */
    private LocalDateTime lastRunTime;
    /** 下次计划运行时间 */
    private LocalDateTime nextRunTime;
    /** 最近错误信息 */
    private String lastErrorMessage;

}
