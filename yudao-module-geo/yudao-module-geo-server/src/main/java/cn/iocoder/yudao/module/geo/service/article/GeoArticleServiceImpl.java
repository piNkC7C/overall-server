package cn.iocoder.yudao.module.geo.service.article;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleBatchReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleWechatHtmlRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleDraftMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import cn.iocoder.yudao.module.geo.service.publish.GeoPublishJobService;
import cn.iocoder.yudao.module.geo.service.task.algorithm.GeoTaskAlgorithmClient;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_IN_TRASH;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_NOT_IN_TRASH;

/**
 * GEO 内容库文章 Service（租户共享）。
 * <p>内容库仅存已发布文章：来源 {@code ai}（草稿池发布）或 {@code manual}（手动添加）；无审核态产品概念。</p>
 */
@Service
@Validated
public class GeoArticleServiceImpl implements GeoArticleService {

    private static final ZoneId SYSTEM_ZONE = ZoneId.of("Asia/Shanghai");

    @Resource
    private GeoArticleMapper articleMapper;
    @Resource
    private GeoArticleDraftMapper draftMapper;
    @Resource
    private GeoTaskMapper taskMapper;
    @Resource
    private GeoAuthorMapper authorMapper;
    @Resource
    private GeoTaskAlgorithmClient algorithmClient;
    @Resource
    private GeoPublishJobService publishJobService;

    @Override
    public Long create(GeoArticleSaveReqVO createReqVO) {
        GeoArticleDO article = new GeoArticleDO();
        article.setTaskId(createReqVO.getTaskId());
        article.setAimonitorProjectId(createReqVO.getAimonitorProjectId());
        article.setAuthorId(createReqVO.getAuthorId());
        String title = StrUtil.trim(createReqVO.getTitle());
        article.setTitle(title);
        article.setSlug(normalizeSlug(createReqVO.getSlug(), title));
        article.setExcerpt(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getExcerpt())));
        article.setContent(StrUtil.nullToEmpty(createReqVO.getContent()));
        article.setKeywords(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getKeywords())));
        article.setMetaDescription(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getMetaDescription())));
        article.setCoverImage(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getCoverImage())));
        // 语言仅服务生产任务输出；内容库手工文用库默认值占位
        article.setLanguage("en-US");
        article.setContentOrigin(GeoArticleDO.ORIGIN_MANUAL);
        article.setStatus(GeoArticleDO.STATUS_PUBLISHED);
        article.setReviewStatus(GeoArticleDO.REVIEW_APPROVED);
        article.setReviewNote("");
        article.setReviewedBy("");
        article.setPublishedTime(LocalDateTime.now(SYSTEM_ZONE));
        article.setTrashed(false);
        articleMapper.insert(article);
        return article.getId();
    }

    @Override
    public void update(GeoArticleSaveReqVO updateReqVO) {
        GeoArticleDO existing = validateExists(updateReqVO.getId());
        if (Boolean.TRUE.equals(existing.getTrashed())) {
            throw exception(ARTICLE_IN_TRASH);
        }
        GeoArticleDO updateObj = new GeoArticleDO();
        updateObj.setId(existing.getId());
        updateObj.setAimonitorProjectId(updateReqVO.getAimonitorProjectId());
        updateObj.setAuthorId(updateReqVO.getAuthorId());
        String title = StrUtil.trim(updateReqVO.getTitle());
        updateObj.setTitle(title);
        updateObj.setSlug(normalizeSlug(updateReqVO.getSlug(), title));
        updateObj.setExcerpt(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getExcerpt())));
        updateObj.setContent(StrUtil.nullToEmpty(updateReqVO.getContent()));
        updateObj.setKeywords(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getKeywords())));
        updateObj.setMetaDescription(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getMetaDescription())));
        updateObj.setCoverImage(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getCoverImage())));
        // 语言仅任务产出时写入；内容库编辑不改 language
        articleMapper.updateById(updateObj);
    }

    @Override
    public GeoArticleRespVO get(Long id) {
        return enrichList(List.of(validateExists(id))).get(0);
    }

    @Override
    public PageResult<GeoArticleRespVO> getPage(GeoArticlePageReqVO pageReqVO) {
        PageResult<GeoArticleDO> page = articleMapper.selectPage(pageReqVO);
        return new PageResult<>(enrichList(page.getList()), page.getTotal());
    }

    @Override
    public GeoArticleSummaryRespVO getSummary() {
        List<GeoArticleDO> active = articleMapper.selectAllActive();
        LocalDateTime startOfToday = LocalDate.now(SYSTEM_ZONE).atStartOfDay();
        long aiCount = 0;
        long manualCount = 0;
        long todayCreated = 0;
        for (GeoArticleDO a : active) {
            if (GeoArticleDO.ORIGIN_MANUAL.equals(a.getContentOrigin())) {
                manualCount++;
            } else {
                // ai / 历史 task
                aiCount++;
            }
            if (a.getCreateTime() != null && !a.getCreateTime().isBefore(startOfToday)) {
                todayCreated++;
            }
        }
        GeoArticleSummaryRespVO vo = new GeoArticleSummaryRespVO();
        vo.setTotal((long) active.size());
        vo.setAiCount(aiCount);
        vo.setManualCount(manualCount);
        vo.setTodayCreated(todayCreated);
        vo.setTrashedCount(articleMapper.selectCountTrashed());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveToTrash(Long id) {
        GeoArticleDO existing = validateExists(id);
        if (Boolean.TRUE.equals(existing.getTrashed())) {
            return;
        }
        articleMapper.markTrashedAndClearDraft(id, LocalDateTime.now(SYSTEM_ZONE));
        draftMapper.clearLibraryArticleBind(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchMoveToTrash(GeoArticleBatchReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now(SYSTEM_ZONE);
        int count = 0;
        for (Long id : reqVO.getIds()) {
            GeoArticleDO existing = articleMapper.selectById(id);
            if (existing == null || Boolean.TRUE.equals(existing.getTrashed())) {
                continue;
            }
            articleMapper.markTrashedAndClearDraft(id, now);
            draftMapper.clearLibraryArticleBind(id);
            count++;
        }
        return count;
    }

    @Override
    public void restoreFromTrash(Long id) {
        GeoArticleDO existing = validateExists(id);
        if (!Boolean.TRUE.equals(existing.getTrashed())) {
            throw exception(ARTICLE_NOT_IN_TRASH);
        }
        GeoArticleDO updateObj = new GeoArticleDO();
        updateObj.setId(id);
        updateObj.setTrashed(false);
        updateObj.setTrashedTime(null);
        articleMapper.updateById(updateObj);
    }

    @Override
    public int batchRestoreFromTrash(GeoArticleBatchReqVO reqVO) {
        int count = 0;
        for (Long id : reqVO.getIds()) {
            GeoArticleDO existing = articleMapper.selectById(id);
            if (existing == null || !Boolean.TRUE.equals(existing.getTrashed())) {
                continue;
            }
            GeoArticleDO updateObj = new GeoArticleDO();
            updateObj.setId(id);
            updateObj.setTrashed(false);
            updateObj.setTrashedTime(null);
            articleMapper.updateById(updateObj);
            count++;
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceDelete(Long id) {
        GeoArticleDO existing = validateExists(id);
        if (!Boolean.TRUE.equals(existing.getTrashed())) {
            throw exception(ARTICLE_NOT_IN_TRASH);
        }
        draftMapper.clearLibraryArticleBind(id);
        articleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchForceDelete(GeoArticleBatchReqVO reqVO) {
        int count = 0;
        for (Long id : reqVO.getIds()) {
            GeoArticleDO existing = articleMapper.selectById(id);
            if (existing == null || !Boolean.TRUE.equals(existing.getTrashed())) {
                continue;
            }
            draftMapper.clearLibraryArticleBind(id);
            articleMapper.deleteById(id);
            count++;
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int emptyTrash() {
        List<GeoArticleDO> trashed = articleMapper.selectList(new LambdaQueryWrapper<GeoArticleDO>()
                .eq(GeoArticleDO::getTrashed, true));
        for (GeoArticleDO row : trashed) {
            draftMapper.clearLibraryArticleBind(row.getId());
        }
        return articleMapper.deleteAllTrashed();
    }

    @Override
    public GeoArticleWechatHtmlRespVO exportWechatHtml(Long id) {
        GeoArticleDO article = validateExists(id);
        GeoTaskAlgorithmClient.WechatHtmlResult res = algorithmClient.exportWechatHtml(
                article.getContent(),
                new GeoTaskAlgorithmClient.AlgorithmContext(
                        TenantContextHolder.getTenantId(),
                        SecurityFrameworkUtils.getLoginUserId(),
                        SecurityFrameworkUtils.getLoginUserNickname(),
                        article.getLanguage()
                )
        );
        GeoArticleWechatHtmlRespVO vo = new GeoArticleWechatHtmlRespVO();
        vo.setHtml(res.html());
        vo.setPlain(res.plain());
        return vo;
    }

    private List<GeoArticleRespVO> enrichList(List<GeoArticleDO> articles) {
        if (CollUtil.isEmpty(articles)) {
            return Collections.emptyList();
        }
        Set<Long> taskIds = articles.stream().map(GeoArticleDO::getTaskId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> authorIds = articles.stream().map(GeoArticleDO::getAuthorId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, String> taskNames = taskIds.isEmpty() ? Map.of()
                : taskMapper.selectBatchIds(taskIds).stream()
                .collect(Collectors.toMap(GeoTaskDO::getId, GeoTaskDO::getName, (a, b) -> a));
        Map<Long, String> authorNames = authorIds.isEmpty() ? Map.of()
                : authorMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(GeoAuthorDO::getId, GeoAuthorDO::getName, (a, b) -> a));
        List<GeoArticleRespVO> result = new ArrayList<>(articles.size());
        for (GeoArticleDO a : articles) {
            GeoArticleRespVO vo = BeanUtils.toBean(a, GeoArticleRespVO.class);
            vo.setTaskName(a.getTaskId() == null ? "" : taskNames.getOrDefault(a.getTaskId(), ""));
            vo.setAuthorName(a.getAuthorId() == null ? "" : authorNames.getOrDefault(a.getAuthorId(), ""));
            // 历史 task 对外为 ai
            if (GeoArticleDO.ORIGIN_TASK.equals(vo.getContentOrigin())) {
                vo.setContentOrigin(GeoArticleDO.ORIGIN_AI);
            }
            publishJobService.fillArticleLastPublish(a.getId(), (jobId, status) -> {
                vo.setLastPublishJobId(jobId);
                vo.setLastPublishStatus(status);
            });
            result.add(vo);
        }
        return result;
    }

    private GeoArticleDO validateExists(Long id) {
        if (id == null) {
            throw exception(ARTICLE_NOT_EXISTS);
        }
        GeoArticleDO obj = articleMapper.selectById(id);
        if (obj == null) {
            throw exception(ARTICLE_NOT_EXISTS);
        }
        return obj;
    }

    private static String normalizeSlug(String slug, String title) {
        String raw = StrUtil.isNotBlank(slug) ? slug.trim() : title;
        String normalized = raw.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "");
        return StrUtil.maxLength(StrUtil.blankToDefault(normalized, "article"), 255);
    }

}
