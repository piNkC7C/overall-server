package cn.iocoder.yudao.module.geo.service.article;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftBatchReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftSummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRestoreRevisionReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleRevisionRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDraftDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleDraftMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_DRAFT_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ARTICLE_REVISION_NOT_EXISTS;

@Service
@Validated
public class GeoArticleDraftServiceImpl implements GeoArticleDraftService {

    private static final ZoneId SYSTEM_ZONE = ZoneId.of("Asia/Shanghai");

    @Resource
    private GeoArticleDraftMapper draftMapper;
    @Resource
    private GeoArticleRevisionMapper revisionMapper;
    @Resource
    private GeoArticleMapper articleMapper;
    @Resource
    private GeoTaskMapper taskMapper;
    @Resource
    private GeoAuthorMapper authorMapper;
    @Resource
    private GeoArticleService articleService;

    @Override
    public GeoArticleDraftRespVO get(Long id) {
        return enrichList(List.of(validateExists(id))).get(0);
    }

    @Override
    public PageResult<GeoArticleDraftRespVO> getPage(GeoArticleDraftPageReqVO pageReqVO) {
        PageResult<GeoArticleDraftDO> page = draftMapper.selectPage(pageReqVO);
        return new PageResult<>(enrichList(page.getList()), page.getTotal());
    }

    @Override
    public GeoArticleDraftSummaryRespVO getSummary() {
        List<GeoArticleDraftDO> all = draftMapper.selectAll();
        LocalDateTime startOfToday = LocalDate.now(SYSTEM_ZONE).atStartOfDay();
        long unpublished = 0;
        long published = 0;
        long today = 0;
        for (GeoArticleDraftDO d : all) {
            if (d.getLibraryArticleId() == null) {
                unpublished++;
            } else {
                published++;
            }
            if (d.getCreateTime() != null && !d.getCreateTime().isBefore(startOfToday)) {
                today++;
            }
        }
        GeoArticleDraftSummaryRespVO vo = new GeoArticleDraftSummaryRespVO();
        vo.setTotal((long) all.size());
        vo.setUnpublishedCount(unpublished);
        vo.setPublishedCount(published);
        vo.setTodayCreated(today);
        return vo;
    }

    @Override
    public void update(GeoArticleDraftSaveReqVO updateReqVO) {
        GeoArticleDraftDO existing = validateExists(updateReqVO.getId());
        GeoArticleDraftDO updateObj = new GeoArticleDraftDO();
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
        // 语言仅任务产出时写入；草稿编辑不改 language
        draftMapper.updateById(updateObj);
        // 修改记录仅「立即保存」且标题/正文有变化时写入（信息保存 / 发布前落库不记）
        boolean contentChanged = !StrUtil.equals(StrUtil.nullToEmpty(existing.getTitle()), StrUtil.nullToEmpty(updateObj.getTitle()))
                || !StrUtil.equals(StrUtil.nullToEmpty(existing.getContent()), StrUtil.nullToEmpty(updateObj.getContent()));
        if (Boolean.TRUE.equals(updateReqVO.getRecordRevision()) && contentChanged) {
            // 仅存用户自定义提交说明；系统默认标题由前端按 source 做双语
            String summary = StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getRevisionSummary()));
            insertRevision(existing.getId(), GeoArticleRevisionDO.SOURCE_MANUAL, summary,
                    updateObj.getTitle(), updateObj.getContent(), false);
        }
    }

    @Override
    public void delete(Long id) {
        GeoArticleDraftDO existing = validateExists(id);
        Long taskId = existing.getTaskId();
        revisionMapper.deleteByDraftId(id);
        draftMapper.deleteById(id);
        maybeClearTaskDraftLimitError(taskId);
    }

    @Override
    public int batchDelete(GeoArticleDraftBatchReqVO reqVO) {
        int count = 0;
        Set<Long> touchedTaskIds = new HashSet<>();
        for (Long id : reqVO.getIds()) {
            GeoArticleDraftDO existing = draftMapper.selectById(id);
            if (existing == null) {
                continue;
            }
            if (existing.getTaskId() != null) {
                touchedTaskIds.add(existing.getTaskId());
            }
            revisionMapper.deleteByDraftId(id);
            draftMapper.deleteById(id);
            count++;
        }
        for (Long taskId : touchedTaskIds) {
            maybeClearTaskDraftLimitError(taskId);
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoArticleRespVO publishToLibrary(Long id) {
        return doPublishToLibrary(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoArticleRespVO publishRevision(GeoArticleRestoreRevisionReqVO reqVO) {
        return doPublishToLibrary(reqVO.getDraftId(), reqVO.getRevisionId());
    }

    /**
     * @param revisionId 非空时按该修订标题/正文写入内容库并打「已发布」标签，不改草稿最新正文；空则按草稿最新正文
     */
    private GeoArticleRespVO doPublishToLibrary(Long id, Long revisionId) {
        GeoArticleDraftDO draft = validateExists(id);
        GeoArticleRevisionDO fromRevision = null;
        String publishTitle = draft.getTitle();
        String publishContent = StrUtil.nullToEmpty(draft.getContent());
        if (revisionId != null) {
            fromRevision = revisionMapper.selectById(revisionId);
            if (fromRevision == null || !draft.getId().equals(fromRevision.getDraftId())) {
                throw exception(ARTICLE_REVISION_NOT_EXISTS);
            }
            // 仅用修订内容更新内容库；草稿当前正文保持不动
            publishTitle = StrUtil.blankToDefault(fromRevision.getTitle(), draft.getTitle());
            publishContent = StrUtil.nullToEmpty(fromRevision.getContent());
        }

        Long boundArticleId = draft.getLibraryArticleId();
        GeoArticleDO article = boundArticleId != null ? articleMapper.selectById(boundArticleId) : null;
        boolean targetMissing = boundArticleId != null
                && (article == null || Boolean.TRUE.equals(article.getTrashed()));
        if (targetMissing) {
            // 原内容库文章已删/进回收站：显式解绑旧指针，按首次新建
            draftMapper.clearLibraryBindByDraftId(draft.getId());
            draft.setLibraryArticleId(null);
            draft.setPublishedRevisionId(null);
            if (article != null && Boolean.TRUE.equals(article.getTrashed())) {
                // 避免回收站行仍挂 draftId 双溯源
                articleMapper.clearDraftId(article.getId());
            }
            article = null;
        }
        if (article == null) {
            article = new GeoArticleDO();
            article.setTaskId(draft.getTaskId());
            article.setDraftId(draft.getId());
            article.setTitleId(draft.getTitleId());
            article.setAimonitorProjectId(draft.getAimonitorProjectId());
            article.setAuthorId(draft.getAuthorId());
            article.setTitle(publishTitle);
            article.setSlug(draft.getSlug());
            article.setExcerpt(StrUtil.nullToEmpty(draft.getExcerpt()));
            article.setContent(publishContent);
            article.setKeywords(StrUtil.nullToEmpty(draft.getKeywords()));
            article.setMetaDescription(StrUtil.nullToEmpty(draft.getMetaDescription()));
            article.setCoverImage(StrUtil.nullToEmpty(draft.getCoverImage()));
            article.setLanguage(StrUtil.blankToDefault(draft.getLanguage(), "en-US"));
            article.setContentOrigin(GeoArticleDO.ORIGIN_AI);
            article.setStatus(GeoArticleDO.STATUS_PUBLISHED);
            article.setReviewStatus(GeoArticleDO.REVIEW_APPROVED);
            article.setReviewNote("");
            article.setReviewedBy("");
            article.setPublishedTime(LocalDateTime.now(SYSTEM_ZONE));
            article.setTrashed(false);
            articleMapper.insert(article);
        } else {
            GeoArticleDO updateObj = new GeoArticleDO();
            updateObj.setId(article.getId());
            updateObj.setDraftId(draft.getId());
            updateObj.setTaskId(draft.getTaskId());
            updateObj.setTitleId(draft.getTitleId());
            updateObj.setAimonitorProjectId(draft.getAimonitorProjectId());
            updateObj.setAuthorId(draft.getAuthorId());
            updateObj.setTitle(publishTitle);
            updateObj.setSlug(draft.getSlug());
            updateObj.setExcerpt(StrUtil.nullToEmpty(draft.getExcerpt()));
            updateObj.setContent(publishContent);
            updateObj.setKeywords(StrUtil.nullToEmpty(draft.getKeywords()));
            updateObj.setMetaDescription(StrUtil.nullToEmpty(draft.getMetaDescription()));
            updateObj.setCoverImage(StrUtil.nullToEmpty(draft.getCoverImage()));
            updateObj.setLanguage(StrUtil.blankToDefault(draft.getLanguage(), article.getLanguage()));
            updateObj.setContentOrigin(GeoArticleDO.ORIGIN_AI);
            updateObj.setStatus(GeoArticleDO.STATUS_PUBLISHED);
            updateObj.setReviewStatus(GeoArticleDO.REVIEW_APPROVED);
            updateObj.setPublishedTime(LocalDateTime.now(SYSTEM_ZONE));
            articleMapper.updateById(updateObj);
            article.setId(updateObj.getId());
        }

        // 发布不写修改记录；仅把对应已有修订标为「已发布到内容库」
        revisionMapper.clearPublishedFlag(draft.getId());
        Long publishedRevId = null;
        GeoArticleRevisionDO toMark = fromRevision;
        if (toMark == null) {
            toMark = findLatestRevisionMatchingContent(draft.getId(), publishTitle, publishContent);
        }
        if (toMark != null) {
            GeoArticleRevisionDO mark = new GeoArticleRevisionDO();
            mark.setId(toMark.getId());
            mark.setPublishedToLibrary(true);
            revisionMapper.updateById(mark);
            publishedRevId = toMark.getId();
        }

        GeoArticleDraftDO draftUpdate = new GeoArticleDraftDO();
        draftUpdate.setId(draft.getId());
        draftUpdate.setLibraryArticleId(article.getId());
        draftUpdate.setPublishedRevisionId(publishedRevId);
        draftMapper.updateById(draftUpdate);

        GeoArticleDO libUpdate = new GeoArticleDO();
        libUpdate.setId(article.getId());
        libUpdate.setPublishedRevisionId(publishedRevId);
        articleMapper.updateById(libUpdate);

        // 发布腾出草稿池名额后，清掉任务上残留的「草稿池上限」提示
        maybeClearTaskDraftLimitError(draft.getTaskId());

        return articleService.get(article.getId());
    }

    @Override
    public int batchPublishToLibrary(GeoArticleDraftBatchReqVO reqVO) {
        int count = 0;
        for (Long id : reqVO.getIds()) {
            if (draftMapper.selectById(id) == null) {
                continue;
            }
            publishToLibrary(id);
            count++;
        }
        return count;
    }

    @Override
    public List<GeoArticleRevisionRespVO> getRevisions(Long draftId) {
        validateExists(draftId);
        return revisionMapper.selectListByDraftId(draftId).stream()
                .map(row -> BeanUtils.toBean(row, GeoArticleRevisionRespVO.class))
                .toList();
    }

    @Override
    public GeoArticleDraftRespVO restoreRevision(GeoArticleRestoreRevisionReqVO reqVO) {
        GeoArticleDraftDO existing = validateExists(reqVO.getDraftId());
        GeoArticleRevisionDO revision = revisionMapper.selectById(reqVO.getRevisionId());
        if (revision == null || !existing.getId().equals(revision.getDraftId())) {
            throw exception(ARTICLE_REVISION_NOT_EXISTS);
        }
        String restoredTitle = StrUtil.blankToDefault(revision.getTitle(), existing.getTitle());
        String restoredContent = StrUtil.nullToEmpty(revision.getContent());
        boolean contentChanged = !StrUtil.equals(StrUtil.nullToEmpty(existing.getTitle()), restoredTitle)
                || !StrUtil.equals(StrUtil.nullToEmpty(existing.getContent()), restoredContent);
        GeoArticleDraftDO updateObj = new GeoArticleDraftDO();
        updateObj.setId(existing.getId());
        updateObj.setTitle(restoredTitle);
        updateObj.setContent(restoredContent);
        draftMapper.updateById(updateObj);
        if (contentChanged) {
            insertRevision(existing.getId(), GeoArticleRevisionDO.SOURCE_RESTORE, "",
                    updateObj.getTitle(), updateObj.getContent(), false);
        }
        return get(existing.getId());
    }

    private List<GeoArticleDraftRespVO> enrichList(List<GeoArticleDraftDO> drafts) {
        if (CollUtil.isEmpty(drafts)) {
            return Collections.emptyList();
        }
        Set<Long> taskIds = drafts.stream().map(GeoArticleDraftDO::getTaskId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> authorIds = drafts.stream().map(GeoArticleDraftDO::getAuthorId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, String> taskNames = taskIds.isEmpty() ? Map.of()
                : taskMapper.selectBatchIds(taskIds).stream()
                .collect(Collectors.toMap(GeoTaskDO::getId, GeoTaskDO::getName, (a, b) -> a));
        Map<Long, String> authorNames = authorIds.isEmpty() ? Map.of()
                : authorMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(GeoAuthorDO::getId, GeoAuthorDO::getName, (a, b) -> a));

        Set<Long> libraryIds = drafts.stream()
                .map(GeoArticleDraftDO::getLibraryArticleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, GeoArticleDO> libraryArticles = libraryIds.isEmpty() ? Map.of()
                : articleMapper.selectBatchIds(libraryIds).stream()
                .filter(a -> a != null && !Boolean.TRUE.equals(a.getTrashed()))
                .collect(Collectors.toMap(GeoArticleDO::getId, a -> a, (a, b) -> a));

        List<GeoArticleDraftRespVO> result = new ArrayList<>(drafts.size());
        for (GeoArticleDraftDO d : drafts) {
            GeoArticleDraftRespVO vo = BeanUtils.toBean(d, GeoArticleDraftRespVO.class);
            vo.setTaskName(d.getTaskId() == null ? "" : taskNames.getOrDefault(d.getTaskId(), ""));
            vo.setAuthorName(d.getAuthorId() == null ? "" : authorNames.getOrDefault(d.getAuthorId(), ""));
            boolean exists = d.getLibraryArticleId() != null && libraryArticles.containsKey(d.getLibraryArticleId());
            vo.setLibraryArticleExists(exists);
            // 幽灵指针：展示按未入内容库
            if (d.getLibraryArticleId() != null && !exists) {
                vo.setLibraryArticleId(null);
                vo.setPublished(false);
            } else {
                vo.setPublished(exists);
            }
            result.add(vo);
        }
        return result;
    }

    /**
     * 未入内容库草稿数已低于上限时，清掉任务行上残留的「草稿池上限」错误文案
     *（含历史「审核定稿」快照；列表直接展示 last_error_message，不会自动跟 ErrorCode 文案）。
     */
    private void maybeClearTaskDraftLimitError(Long taskId) {
        if (taskId == null) {
            return;
        }
        GeoTaskDO task = taskMapper.selectById(taskId);
        if (task == null) {
            return;
        }
        String msg = StrUtil.nullToEmpty(task.getLastErrorMessage());
        if (msg.isEmpty()) {
            return;
        }
        String lower = msg.toLowerCase(Locale.ROOT);
        boolean draftLimitHint = msg.contains("草稿池上限")
                || lower.contains("draft pool limit");
        if (!draftLimitHint) {
            return;
        }
        int draftLimit = task.getDraftLimit() == null ? 10 : task.getDraftLimit();
        long unpublished = draftMapper.selectUnpublishedCountByTask(taskId);
        if (unpublished >= draftLimit) {
            return;
        }
        GeoTaskDO upd = new GeoTaskDO();
        upd.setId(taskId);
        upd.setLastErrorMessage("");
        taskMapper.updateById(upd);
    }

    private GeoArticleDraftDO validateExists(Long id) {
        if (id == null) {
            throw exception(ARTICLE_DRAFT_NOT_EXISTS);
        }
        GeoArticleDraftDO obj = draftMapper.selectById(id);
        if (obj == null) {
            throw exception(ARTICLE_DRAFT_NOT_EXISTS);
        }
        return obj;
    }

    private GeoArticleRevisionDO insertRevision(Long draftId, String source, String summary,
                                               String title, String content, boolean publishedToLibrary) {
        GeoArticleRevisionDO rev = new GeoArticleRevisionDO();
        rev.setDraftId(draftId);
        rev.setSource(source);
        rev.setSummary(StrUtil.maxLength(StrUtil.nullToEmpty(summary), 80));
        rev.setTitle(StrUtil.maxLength(StrUtil.nullToEmpty(title), 255));
        rev.setContent(StrUtil.nullToEmpty(content));
        rev.setPublishedToLibrary(publishedToLibrary);
        revisionMapper.insert(rev);
        return rev;
    }

    private GeoArticleRevisionDO findLatestRevisionMatchingContent(Long draftId, String title, String content) {
        String t = StrUtil.nullToEmpty(title);
        String c = StrUtil.nullToEmpty(content);
        for (GeoArticleRevisionDO rev : revisionMapper.selectListByDraftId(draftId)) {
            if (StrUtil.equals(t, StrUtil.nullToEmpty(rev.getTitle()))
                    && StrUtil.equals(c, StrUtil.nullToEmpty(rev.getContent()))) {
                return rev;
            }
        }
        return null;
    }

    private static String normalizeSlug(String slug, String title) {
        String raw = StrUtil.isNotBlank(slug) ? slug.trim() : title;
        String normalized = raw.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "");
        return StrUtil.maxLength(StrUtil.blankToDefault(normalized, "article"), 255);
    }

}
