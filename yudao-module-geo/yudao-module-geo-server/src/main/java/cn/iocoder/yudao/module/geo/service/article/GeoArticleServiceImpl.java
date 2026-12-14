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
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRestoreRevisionReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleReviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRevisionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleWechatHtmlRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.category.GeoContentCategoryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.category.GeoContentCategoryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import cn.iocoder.yudao.module.geo.service.task.algorithm.GeoTaskAlgorithmClient;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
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
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_REVISION_NOT_EXISTS;

/**
 * GEO 内容库文章 Service 实现类（租户共享）。
 * <p>审核与发布强门禁：AI 初稿默认 pending，需人工审核通过（approved）后方可进入发布阶段；
 * 社媒账号模块尚未开发，审核通过后保持待发布态。</p>
 */
@Service
@Validated
public class GeoArticleServiceImpl implements GeoArticleService {

    private static final ZoneId SYSTEM_ZONE = ZoneId.of("Asia/Shanghai");

    @Resource
    private GeoArticleMapper articleMapper;
    @Resource
    private GeoArticleRevisionMapper revisionMapper;
    @Resource
    private GeoTaskMapper taskMapper;
    @Resource
    private GeoAuthorMapper authorMapper;
    @Resource
    private GeoContentCategoryMapper categoryMapper;
    @Resource
    private GeoTaskAlgorithmClient algorithmClient;

    @Override
    public Long create(GeoArticleSaveReqVO createReqVO) {
        GeoArticleDO article = new GeoArticleDO();
        article.setTaskId(createReqVO.getTaskId());
        article.setAimonitorProjectId(createReqVO.getAimonitorProjectId());
        article.setCategoryId(createReqVO.getCategoryId());
        article.setAuthorId(createReqVO.getAuthorId());
        String title = StrUtil.trim(createReqVO.getTitle());
        article.setTitle(title);
        article.setSlug(normalizeSlug(createReqVO.getSlug(), title));
        article.setExcerpt(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getExcerpt())));
        article.setContent(StrUtil.nullToEmpty(createReqVO.getContent()));
        article.setKeywords(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getKeywords())));
        article.setMetaDescription(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getMetaDescription())));
        article.setCoverImage(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getCoverImage())));
        article.setLanguage(StrUtil.blankToDefault(StrUtil.trim(createReqVO.getLanguage()), "en-US"));
        article.setContentOrigin(createReqVO.getTaskId() != null ? GeoArticleDO.ORIGIN_TASK : GeoArticleDO.ORIGIN_MANUAL);
        article.setStatus(GeoArticleDO.STATUS_DRAFT);
        article.setReviewStatus(GeoArticleDO.REVIEW_PENDING);
        article.setReviewNote("");
        article.setReviewedBy("");
        article.setTrashed(false);
        articleMapper.insert(article);
        insertRevision(article.getId(), GeoArticleRevisionDO.SOURCE_MANUAL, "Manual create",
                article.getTitle(), article.getContent(), false);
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
        updateObj.setCategoryId(updateReqVO.getCategoryId());
        updateObj.setAuthorId(updateReqVO.getAuthorId());
        String title = StrUtil.trim(updateReqVO.getTitle());
        updateObj.setTitle(title);
        updateObj.setSlug(normalizeSlug(updateReqVO.getSlug(), title));
        updateObj.setExcerpt(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getExcerpt())));
        updateObj.setContent(StrUtil.nullToEmpty(updateReqVO.getContent()));
        updateObj.setKeywords(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getKeywords())));
        updateObj.setMetaDescription(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getMetaDescription())));
        updateObj.setCoverImage(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getCoverImage())));
        updateObj.setLanguage(StrUtil.blankToDefault(StrUtil.trim(updateReqVO.getLanguage()), existing.getLanguage()));
        // 无论草稿还是定稿均支持手动修改正文与元数据，保留当前审核/定稿状态
        articleMapper.updateById(updateObj);
        insertRevision(existing.getId(), GeoArticleRevisionDO.SOURCE_MANUAL, "Manual save",
                updateObj.getTitle(), updateObj.getContent(), false);
    }

    @Override
    public GeoArticleRespVO get(Long id) {
        GeoArticleDO article = validateExists(id);
        return enrichList(List.of(article)).get(0);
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
        long draftCount = 0;
        long finalCount = 0;
        long todayCreated = 0;
        for (GeoArticleDO a : active) {
            if (GeoArticleDO.REVIEW_APPROVED.equals(a.getReviewStatus())) {
                finalCount++;
            } else {
                draftCount++;
            }
            if (a.getCreateTime() != null && !a.getCreateTime().isBefore(startOfToday)) {
                todayCreated++;
            }
        }
        GeoArticleSummaryRespVO vo = new GeoArticleSummaryRespVO();
        vo.setTotal((long) active.size());
        vo.setDraftCount(draftCount);
        vo.setFinalCount(finalCount);
        vo.setTodayCreated(todayCreated);
        vo.setTrashedCount(articleMapper.selectCountTrashed());
        return vo;
    }

    @Override
    public List<GeoArticleRevisionRespVO> getRevisions(Long articleId) {
        validateExists(articleId);
        return revisionMapper.selectListByArticleId(articleId).stream().map(row -> {
            GeoArticleRevisionRespVO vo = BeanUtils.toBean(row, GeoArticleRevisionRespVO.class);
            return vo;
        }).toList();
    }

    @Override
    public GeoArticleRespVO restoreRevision(GeoArticleRestoreRevisionReqVO reqVO) {
        GeoArticleDO existing = validateExists(reqVO.getArticleId());
        if (Boolean.TRUE.equals(existing.getTrashed())) {
            throw exception(ARTICLE_IN_TRASH);
        }
        GeoArticleRevisionDO revision = revisionMapper.selectById(reqVO.getRevisionId());
        if (revision == null || !existing.getId().equals(revision.getArticleId())) {
            throw exception(ARTICLE_REVISION_NOT_EXISTS);
        }
        GeoArticleDO updateObj = new GeoArticleDO();
        updateObj.setId(existing.getId());
        updateObj.setTitle(StrUtil.blankToDefault(revision.getTitle(), existing.getTitle()));
        updateObj.setContent(StrUtil.nullToEmpty(revision.getContent()));
        articleMapper.updateById(updateObj);
        insertRevision(existing.getId(), GeoArticleRevisionDO.SOURCE_RESTORE,
                "Restore revision #" + revision.getId(),
                updateObj.getTitle(), updateObj.getContent(), false);
        return get(existing.getId());
    }

    @Override
    public void recordAiGenerateRevision(Long articleId, String title, String content) {
        if (articleId == null) {
            return;
        }
        insertRevision(articleId, GeoArticleRevisionDO.SOURCE_AI_GENERATE, "AI generate",
                title, content, false);
    }

    @Override
    public GeoArticleRespVO review(Long id, GeoArticleReviewReqVO reqVO) {
        GeoArticleDO existing = validateExists(id);
        if (Boolean.TRUE.equals(existing.getTrashed())) {
            throw exception(ARTICLE_IN_TRASH);
        }
        String reviewStatus = normalizeReviewStatus(reqVO.getReviewStatus());
        GeoArticleDO updateObj = new GeoArticleDO();
        updateObj.setId(id);
        updateObj.setReviewStatus(reviewStatus);
        updateObj.setReviewNote(StrUtil.nullToEmpty(StrUtil.trim(reqVO.getReviewNote())));
        updateObj.setReviewedBy(resolveReviewerName());
        updateObj.setReviewedTime(LocalDateTime.now(SYSTEM_ZONE));
        articleMapper.updateById(updateObj);
        // 发布到内容库：在当前正文上记一版并打标签
        if (GeoArticleDO.REVIEW_APPROVED.equals(reviewStatus)) {
            GeoArticleDO latest = articleMapper.selectById(id);
            revisionMapper.clearPublishedFlag(id);
            insertRevision(id, GeoArticleRevisionDO.SOURCE_PUBLISH, "Published to content library",
                    latest != null ? latest.getTitle() : existing.getTitle(),
                    latest != null ? latest.getContent() : existing.getContent(),
                    true);
        }
        return get(id);
    }

    @Override
    public int batchReview(GeoArticleBatchReqVO reqVO) {
        String reviewStatus = normalizeReviewStatus(reqVO.getReviewStatus());
        String reviewNote = StrUtil.nullToEmpty(StrUtil.trim(reqVO.getReviewNote()));
        String reviewer = resolveReviewerName();
        LocalDateTime now = LocalDateTime.now(SYSTEM_ZONE);
        int updated = 0;
        for (Long id : reqVO.getIds()) {
            GeoArticleDO existing = articleMapper.selectById(id);
            if (existing == null || Boolean.TRUE.equals(existing.getTrashed())) {
                continue;
            }
            GeoArticleDO updateObj = new GeoArticleDO();
            updateObj.setId(id);
            updateObj.setReviewStatus(reviewStatus);
            if (StrUtil.isNotBlank(reviewNote)) {
                updateObj.setReviewNote(reviewNote);
            }
            updateObj.setReviewedBy(reviewer);
            updateObj.setReviewedTime(now);
            articleMapper.updateById(updateObj);
            if (GeoArticleDO.REVIEW_APPROVED.equals(reviewStatus)) {
                revisionMapper.clearPublishedFlag(id);
                insertRevision(id, GeoArticleRevisionDO.SOURCE_PUBLISH, "Published to content library",
                        existing.getTitle(), existing.getContent(), true);
            }
            updated++;
        }
        return updated;
    }

    @Override
    public void moveToTrash(Long id) {
        GeoArticleDO existing = validateExists(id);
        if (Boolean.TRUE.equals(existing.getTrashed())) {
            return;
        }
        GeoArticleDO updateObj = new GeoArticleDO();
        updateObj.setId(id);
        updateObj.setTrashed(true);
        updateObj.setTrashedTime(LocalDateTime.now(SYSTEM_ZONE));
        articleMapper.updateById(updateObj);
    }

    @Override
    public int batchMoveToTrash(GeoArticleBatchReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now(SYSTEM_ZONE);
        int count = 0;
        for (Long id : reqVO.getIds()) {
            GeoArticleDO existing = articleMapper.selectById(id);
            if (existing == null || Boolean.TRUE.equals(existing.getTrashed())) {
                continue;
            }
            GeoArticleDO updateObj = new GeoArticleDO();
            updateObj.setId(id);
            updateObj.setTrashed(true);
            updateObj.setTrashedTime(now);
            articleMapper.updateById(updateObj);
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
    public void forceDelete(Long id) {
        GeoArticleDO existing = validateExists(id);
        if (!Boolean.TRUE.equals(existing.getTrashed())) {
            throw exception(ARTICLE_NOT_IN_TRASH);
        }
        revisionMapper.deleteByArticleId(id);
        articleMapper.deleteById(id);
    }

    @Override
    public int batchForceDelete(GeoArticleBatchReqVO reqVO) {
        int count = 0;
        for (Long id : reqVO.getIds()) {
            GeoArticleDO existing = articleMapper.selectById(id);
            if (existing == null || !Boolean.TRUE.equals(existing.getTrashed())) {
                continue;
            }
            revisionMapper.deleteByArticleId(id);
            articleMapper.deleteById(id);
            count++;
        }
        return count;
    }

    @Override
    public int emptyTrash() {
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
        Set<Long> catIds = articles.stream().map(GeoArticleDO::getCategoryId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, String> taskNames = taskIds.isEmpty() ? Map.of()
                : taskMapper.selectBatchIds(taskIds).stream()
                .collect(Collectors.toMap(GeoTaskDO::getId, GeoTaskDO::getName, (a, b) -> a));
        Map<Long, String> authorNames = authorIds.isEmpty() ? Map.of()
                : authorMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(GeoAuthorDO::getId, GeoAuthorDO::getName, (a, b) -> a));
        Map<Long, String> catNames = catIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(catIds).stream()
                .collect(Collectors.toMap(GeoContentCategoryDO::getId, GeoContentCategoryDO::getName, (a, b) -> a));

        List<GeoArticleRespVO> result = new ArrayList<>(articles.size());
        for (GeoArticleDO a : articles) {
            GeoArticleRespVO vo = BeanUtils.toBean(a, GeoArticleRespVO.class);
            vo.setTaskName(a.getTaskId() == null ? "" : taskNames.getOrDefault(a.getTaskId(), ""));
            vo.setAuthorName(a.getAuthorId() == null ? "" : authorNames.getOrDefault(a.getAuthorId(), ""));
            vo.setCategoryName(a.getCategoryId() == null ? "" : catNames.getOrDefault(a.getCategoryId(), ""));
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

    private static String normalizeReviewStatus(String raw) {
        String s = StrUtil.trim(raw);
        if (GeoArticleDO.REVIEW_APPROVED.equals(s)) {
            return GeoArticleDO.REVIEW_APPROVED;
        }
        return GeoArticleDO.REVIEW_PENDING;
    }

    private static String resolveReviewerName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        if (StrUtil.isNotBlank(nickname)) {
            return StrUtil.maxLength(nickname.trim(), 64);
        }
        Long uid = SecurityFrameworkUtils.getLoginUserId();
        return uid == null ? "admin" : String.valueOf(uid);
    }

    private static String normalizeSlug(String slug, String title) {
        String raw = StrUtil.isNotBlank(slug) ? slug.trim() : title;
        String normalized = raw.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "");
        return StrUtil.maxLength(StrUtil.blankToDefault(normalized, "article"), 255);
    }

    private void insertRevision(Long articleId, String source, String summary,
                                String title, String content, boolean publishedToLibrary) {
        GeoArticleRevisionDO rev = new GeoArticleRevisionDO();
        rev.setArticleId(articleId);
        rev.setSource(source);
        rev.setSummary(StrUtil.maxLength(StrUtil.nullToEmpty(summary), 255));
        rev.setTitle(StrUtil.maxLength(StrUtil.nullToEmpty(title), 255));
        rev.setContent(StrUtil.nullToEmpty(content));
        rev.setPublishedToLibrary(publishedToLibrary);
        revisionMapper.insert(rev);
    }

}
