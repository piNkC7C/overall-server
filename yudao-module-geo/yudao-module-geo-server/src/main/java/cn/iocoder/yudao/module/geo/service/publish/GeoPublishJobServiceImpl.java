package cn.iocoder.yudao.module.geo.service.publish;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoPublishJobDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoPublishJobItemDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.publish.GeoPublishJobItemMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.publish.GeoPublishJobMapper;
import cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

@Service
@Validated
public class GeoPublishJobServiceImpl implements GeoPublishJobService {

    private static final String CONNECTOR_NOT_READY = ErrorCodeConstants.ARTICLE_PUBLISH_CHANNEL_NOT_READY.getMsg();

    @Resource
    private GeoPublishJobMapper jobMapper;
    @Resource
    private GeoPublishJobItemMapper itemMapper;
    @Resource
    private GeoArticleMapper articleMapper;
    @Resource
    private GeoPublishSourceBindService bindService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createManual(GeoPublishJobCreateReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getArticleIds())) {
            throw exception(PUBLISH_JOB_NO_ARTICLES);
        }
        if (CollUtil.isEmpty(reqVO.getTargets())) {
            throw exception(PUBLISH_JOB_NO_SOURCES);
        }
        bindService.validateTargets(reqVO.getTargets());
        List<GeoArticleDO> articles = loadActiveArticles(reqVO.getArticleIds());
        assertArticlesNotInProgress(articles.stream().map(GeoArticleDO::getId).toList());
        return createJob(GeoPublishJobDO.TRIGGER_MANUAL, articles, reqVO.getTargets());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long retry(Long jobId) {
        GeoPublishJobDO old = validateExists(jobId);
        if (!GeoPublishJobDO.STATUS_FAILED.equals(old.getStatus())) {
            throw exception(PUBLISH_JOB_NOT_FAILED);
        }
        List<GeoPublishJobItemDO> oldItems = itemMapper.selectByJobId(jobId);
        if (CollUtil.isEmpty(oldItems)) {
            throw exception(PUBLISH_JOB_NO_ARTICLES);
        }
        // 按原明细重建：文章去重 + 目标去重
        LinkedHashSet<Long> articleIds = new LinkedHashSet<>();
        List<GeoPublishTargetVO> targets = new ArrayList<>();
        Set<String> targetKeys = new HashSet<>();
        for (GeoPublishJobItemDO item : oldItems) {
            articleIds.add(item.getArticleId());
            String key = item.getTargetType() + "|" + item.getPlatformCode() + "|" + item.getSocialAccountId()
                    + "|" + item.getChannelId() + "|" + item.getSiteId();
            if (targetKeys.add(key)) {
                GeoPublishTargetVO t = new GeoPublishTargetVO();
                t.setTargetType(item.getTargetType());
                t.setPlatformCode(item.getPlatformCode());
                t.setSocialAccountId(item.getSocialAccountId());
                t.setChannelId(item.getChannelId());
                t.setSiteId(item.getSiteId());
                t.setLabel(item.getTargetLabel());
                targets.add(t);
            }
        }
        bindService.validateTargets(targets);
        List<GeoArticleDO> articles = loadActiveArticles(new ArrayList<>(articleIds));
        // 重试建新任务：仅禁止同文仍有其它进行中任务
        assertArticlesNotInProgress(new ArrayList<>(articleIds));
        return createJob(GeoPublishJobDO.TRIGGER_RETRY, articles, targets);
    }

    @Override
    public GeoPublishJobRespVO get(Long id) {
        GeoPublishJobDO job = validateExists(id);
        GeoPublishJobRespVO vo = BeanUtils.toBean(job, GeoPublishJobRespVO.class);
        vo.setItems(itemMapper.selectByJobId(id).stream()
                .map(row -> BeanUtils.toBean(row, GeoPublishJobItemRespVO.class))
                .collect(Collectors.toList()));
        return vo;
    }

    @Override
    public GeoPublishJobRespVO getStatus(Long id) {
        return get(id);
    }

    @Override
    public PageResult<GeoPublishJobRespVO> getPage(GeoPublishJobPageReqVO reqVO) {
        PageResult<GeoPublishJobDO> page = jobMapper.selectPage(reqVO);
        List<GeoPublishJobRespVO> list = new ArrayList<>();
        for (GeoPublishJobDO job : page.getList()) {
            if (reqVO.getArticleId() != null) {
                boolean hit = itemMapper.selectByJobId(job.getId()).stream()
                        .anyMatch(i -> reqVO.getArticleId().equals(i.getArticleId()));
                if (!hit) {
                    continue;
                }
            }
            GeoPublishJobRespVO vo = BeanUtils.toBean(job, GeoPublishJobRespVO.class);
            list.add(vo);
        }
        // articleId 过滤在内存时 total 不精确；无 articleId 时用 DB total
        long total = reqVO.getArticleId() == null ? page.getTotal() : list.size();
        return new PageResult<>(list, total);
    }

    @Override
    public GeoPublishJobSummaryRespVO getSummary() {
        GeoPublishJobSummaryRespVO vo = new GeoPublishJobSummaryRespVO();
        vo.setTotalCount(jobMapper.selectCount());
        vo.setRunningCount(jobMapper.selectCount(GeoPublishJobDO::getStatus, GeoPublishJobDO.STATUS_RUNNING)
                + jobMapper.selectCount(GeoPublishJobDO::getStatus, GeoPublishJobDO.STATUS_QUEUED));
        vo.setCompletedCount(jobMapper.selectCount(GeoPublishJobDO::getStatus, GeoPublishJobDO.STATUS_COMPLETED));
        vo.setFailedCount(jobMapper.selectCount(GeoPublishJobDO::getStatus, GeoPublishJobDO.STATUS_FAILED));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        GeoPublishJobDO job = validateExists(id);
        if (GeoPublishJobDO.STATUS_QUEUED.equals(job.getStatus())
                || GeoPublishJobDO.STATUS_RUNNING.equals(job.getStatus())) {
            throw exception(PUBLISH_JOB_IN_PROGRESS);
        }
        itemMapper.selectByJobId(id).forEach(i -> itemMapper.deleteById(i.getId()));
        jobMapper.deleteById(id);
    }

    @Override
    public void fillArticleLastPublish(Long articleId, BiConsumer<Long, String> consumer) {
        if (articleId == null || consumer == null) {
            return;
        }
        GeoPublishJobItemDO latestItem = itemMapper.selectLatestByArticleId(articleId);
        if (latestItem == null) {
            consumer.accept(null, null);
            return;
        }
        GeoPublishJobDO job = jobMapper.selectById(latestItem.getJobId());
        if (job == null) {
            consumer.accept(null, null);
            return;
        }
        consumer.accept(job.getId(), job.getStatus());
    }

    private Long createJob(String triggerType, List<GeoArticleDO> articles, List<GeoPublishTargetVO> targets) {
        GeoPublishJobDO job = new GeoPublishJobDO();
        job.setTriggerType(triggerType);
        job.setStatus(GeoPublishJobDO.STATUS_QUEUED);
        job.setCurrentStep(GeoPublishJobDO.STEP_VALIDATE);
        job.setProgressPercent(0);
        job.setLogsJson("[]");
        job.setArticleCount(articles.size());
        job.setTargetCount(targets.size());
        job.setItemCount(articles.size() * targets.size());
        job.setSuccessCount(0);
        job.setFailedCount(0);
        jobMapper.insert(job);

        int sort = 0;
        for (GeoArticleDO article : articles) {
            for (GeoPublishTargetVO target : targets) {
                GeoPublishJobItemDO item = new GeoPublishJobItemDO();
                item.setJobId(job.getId());
                item.setArticleId(article.getId());
                item.setArticleTitle(StrUtil.blankToDefault(article.getTitle(), ""));
                item.setTargetType(target.getTargetType().trim());
                item.setTargetLabel(bindService.buildTargetLabel(target));
                item.setPlatformCode(StrUtil.trim(target.getPlatformCode()));
                item.setSocialAccountId(target.getSocialAccountId());
                item.setChannelId(target.getChannelId());
                item.setSiteId(target.getSiteId());
                item.setStatus(GeoPublishJobItemDO.STATUS_PENDING);
                item.setSort(sort++);
                itemMapper.insert(item);
            }
        }

        Long jobId = job.getId();
        Long tenantId = TenantContextHolder.getTenantId();
        scheduleStub(tenantId, jobId);
        return jobId;
    }

    private void scheduleStub(Long tenantId, Long jobId) {
        Runnable task = () -> {
            try {
                Thread.sleep(400L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (tenantId != null) {
                TenantUtils.execute(tenantId, () -> runStub(jobId));
            } else {
                runStub(jobId);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    CompletableFuture.runAsync(task);
                }
            });
        } else {
            CompletableFuture.runAsync(task);
        }
    }

    private void runStub(Long jobId) {
        GeoPublishJobDO job = jobMapper.selectById(jobId);
        if (job == null) {
            return;
        }
        List<String> logs = new ArrayList<>();
        advance(job, GeoPublishJobDO.STATUS_RUNNING, GeoPublishJobDO.STEP_VALIDATE, 10, logs, "Validated articles and targets");
        sleepQuiet(300);
        advance(job, GeoPublishJobDO.STATUS_RUNNING, GeoPublishJobDO.STEP_PREPARE, 30, logs, "Prepared publish payload");
        sleepQuiet(300);
        advance(job, GeoPublishJobDO.STATUS_RUNNING, GeoPublishJobDO.STEP_PUBLISH, 60, logs, "Publishing to targets");

        List<GeoPublishJobItemDO> items = itemMapper.selectByJobId(jobId);
        int success = 0;
        int failed = 0;
        for (GeoPublishJobItemDO item : items) {
            GeoPublishJobItemDO running = new GeoPublishJobItemDO();
            running.setId(item.getId());
            running.setStatus(GeoPublishJobItemDO.STATUS_RUNNING);
            itemMapper.updateById(running);
            sleepQuiet(120);
            GeoPublishJobItemDO done = new GeoPublishJobItemDO();
            done.setId(item.getId());
            // 连接器未就绪：子项失败，但进度流程完整演示
            done.setStatus(GeoPublishJobItemDO.STATUS_FAILED);
            done.setErrorMessage(CONNECTOR_NOT_READY);
            itemMapper.updateById(done);
            failed++;
            logs.add("Failed: " + item.getArticleTitle() + " → " + item.getTargetLabel());
        }

        job.setSuccessCount(success);
        job.setFailedCount(failed);
        job.setFinishedTime(LocalDateTime.now());
        job.setProgressPercent(100);
        job.setCurrentStep(GeoPublishJobDO.STEP_FINALIZE);
        job.setStatus(failed > 0 ? GeoPublishJobDO.STATUS_FAILED : GeoPublishJobDO.STATUS_COMPLETED);
        job.setErrorMessage(failed > 0 ? CONNECTOR_NOT_READY : null);
        job.setLogsJson(JSONUtil.toJsonStr(logs));
        jobMapper.updateById(job);
    }

    private void advance(GeoPublishJobDO job, String status, String step, int percent,
                         List<String> logs, String message) {
        logs.add(message);
        GeoPublishJobDO update = new GeoPublishJobDO();
        update.setId(job.getId());
        update.setStatus(status);
        update.setCurrentStep(step);
        update.setProgressPercent(percent);
        update.setLogsJson(JSONUtil.toJsonStr(logs));
        if (job.getStartedTime() == null && GeoPublishJobDO.STATUS_RUNNING.equals(status)) {
            update.setStartedTime(LocalDateTime.now());
            job.setStartedTime(update.getStartedTime());
        }
        jobMapper.updateById(update);
        job.setStatus(status);
        job.setCurrentStep(step);
        job.setProgressPercent(percent);
    }

    private void sleepQuiet(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 解耦后：仅禁止同文并行外发（queued/running）；completed 允许再次发布 */
    private void assertArticlesNotInProgress(List<Long> articleIds) {
        if (CollUtil.isEmpty(articleIds)) {
            return;
        }
        for (Long articleId : articleIds) {
            if (articleId == null) {
                continue;
            }
            GeoPublishJobItemDO latestItem = itemMapper.selectLatestByArticleId(articleId);
            if (latestItem == null) {
                continue;
            }
            GeoPublishJobDO job = jobMapper.selectById(latestItem.getJobId());
            if (job == null) {
                continue;
            }
            if (GeoPublishJobDO.STATUS_QUEUED.equals(job.getStatus())
                    || GeoPublishJobDO.STATUS_RUNNING.equals(job.getStatus())) {
                throw exception(PUBLISH_JOB_IN_PROGRESS);
            }
        }
    }

    private List<GeoArticleDO> loadActiveArticles(List<Long> ids) {
        List<GeoArticleDO> list = new ArrayList<>();
        for (Long id : ids) {
            list.add(requireActiveArticle(id));
        }
        return list;
    }

    private GeoArticleDO requireActiveArticle(Long id) {
        GeoArticleDO article = articleMapper.selectById(id);
        if (article == null) {
            throw exception(ARTICLE_NOT_EXISTS);
        }
        if (Boolean.TRUE.equals(article.getTrashed())) {
            throw exception(ARTICLE_IN_TRASH);
        }
        return article;
    }

    private GeoPublishJobDO validateExists(Long id) {
        GeoPublishJobDO job = jobMapper.selectById(id);
        if (job == null) {
            throw exception(PUBLISH_JOB_NOT_EXISTS);
        }
        return job;
    }

}
