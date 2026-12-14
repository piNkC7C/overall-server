package cn.iocoder.yudao.module.geo.service.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskRunRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.category.GeoContentCategoryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.prompt.GeoPromptDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskRunDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.category.GeoContentCategoryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.prompt.GeoPromptMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskRunMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.service.task.algorithm.GeoTaskAlgorithmClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_ALREADY_RUNNING;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_ARTICLE_LIMIT_REACHED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_DRAFT_LIMIT_REACHED;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_TITLE_LIBRARY_EMPTY;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TASK_TOO_MANY_KNOWLEDGE_BASES;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_LIBRARY_NOT_EXISTS;

/**
 * GEO 内容生产任务 Service 实现类（租户共享）。
 */
@Service
@Validated
@Slf4j
public class GeoTaskServiceImpl implements GeoTaskService {

    private static final ZoneId SYSTEM_ZONE = ZoneId.of("Asia/Shanghai");
    private static final int MAX_KNOWLEDGE_BASES = 5;

    private final Set<Long> runningTaskIds = ConcurrentHashMap.newKeySet();

    @Resource
    private GeoTaskMapper taskMapper;
    @Resource
    private GeoTaskRunMapper taskRunMapper;
    @Resource
    private GeoArticleMapper articleMapper;
    @Resource
    private GeoArticleRevisionMapper articleRevisionMapper;
    @Resource
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource
    private GeoTitleMapper titleMapper;
    @Resource
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource
    private GeoImageLibraryMapper imageLibraryMapper;
    @Resource
    private GeoImageMapper imageMapper;
    @Resource
    private GeoAuthorMapper authorMapper;
    @Resource
    private GeoContentCategoryMapper categoryMapper;
    @Resource
    private GeoPromptMapper promptMapper;
    @Resource
    private GeoTaskAlgorithmClient algorithmClient;

    @Override
    public Long create(GeoTaskSaveReqVO createReqVO) {
        validateSaveReq(createReqVO);
        GeoTaskDO task = buildTaskEntity(createReqVO, null);
        task.setCreatedCount(0);
        task.setTitleCursor(0);
        task.setLastErrorMessage("");
        if (GeoTaskDO.STATUS_ACTIVE.equals(task.getStatus())) {
            task.setNextRunTime(LocalDateTime.now(SYSTEM_ZONE));
        }
        taskMapper.insert(task);
        return task.getId();
    }

    @Override
    public void update(GeoTaskSaveReqVO updateReqVO) {
        GeoTaskDO existing = validateExists(updateReqVO.getId());
        validateSaveReq(updateReqVO);
        GeoTaskDO updateObj = buildTaskEntity(updateReqVO, existing);
        updateObj.setId(existing.getId());
        if (GeoTaskDO.STATUS_ACTIVE.equals(updateObj.getStatus()) && existing.getNextRunTime() == null) {
            updateObj.setNextRunTime(LocalDateTime.now(SYSTEM_ZONE));
        }
        taskMapper.updateById(updateObj);
        if (updateReqVO.getPromptId() == null && existing.getPromptId() != null) {
            taskMapper.clearPromptId(existing.getId());
        }
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        taskMapper.deleteById(id);
        taskRunMapper.deleteByTaskId(id);
    }

    @Override
    public GeoTaskRespVO get(Long id) {
        GeoTaskDO task = validateExists(id);
        return enrichList(List.of(task)).get(0);
    }

    @Override
    public PageResult<GeoTaskRespVO> getPage(GeoTaskPageReqVO pageReqVO) {
        PageResult<GeoTaskDO> page = taskMapper.selectPage(pageReqVO);
        return new PageResult<>(enrichList(page.getList()), page.getTotal());
    }

    @Override
    public List<GeoTaskRespVO> getSimpleList() {
        List<GeoTaskDO> list = taskMapper.selectList(new LambdaQueryWrapperX<GeoTaskDO>()
                .orderByDesc(GeoTaskDO::getId));
        return list.stream().map(t -> {
            GeoTaskRespVO vo = new GeoTaskRespVO();
            vo.setId(t.getId());
            vo.setName(t.getName());
            vo.setStatus(t.getStatus());
            return vo;
        }).toList();
    }

    @Override
    public GeoTaskSummaryRespVO getSummary() {
        long totalTasks = taskMapper.selectCount();
        long activeTasks = taskMapper.selectCountByStatus(GeoTaskDO.STATUS_ACTIVE);
        List<GeoArticleDO> activeArticles = articleMapper.selectAllActive();
        long draftCount = activeArticles.stream()
                .filter(a -> a.getTaskId() != null && !GeoArticleDO.REVIEW_APPROVED.equals(a.getReviewStatus()))
                .count();
        long finalCount = activeArticles.stream()
                .filter(a -> a.getTaskId() != null && GeoArticleDO.REVIEW_APPROVED.equals(a.getReviewStatus()))
                .count();
        GeoTaskSummaryRespVO vo = new GeoTaskSummaryRespVO();
        vo.setTotalTasks(totalTasks);
        vo.setActiveTasks(activeTasks);
        vo.setDraftCount(draftCount);
        vo.setFinalCount(finalCount);
        return vo;
    }

    @Override
    public GeoTaskRespVO toggleStatus(Long id, String targetStatus) {
        GeoTaskDO task = validateExists(id);
        String nextStatus;
        if (GeoTaskDO.STATUS_ACTIVE.equals(targetStatus) || GeoTaskDO.STATUS_PAUSED.equals(targetStatus)) {
            nextStatus = targetStatus;
        } else {
            nextStatus = GeoTaskDO.STATUS_ACTIVE.equals(task.getStatus())
                    ? GeoTaskDO.STATUS_PAUSED : GeoTaskDO.STATUS_ACTIVE;
        }
        GeoTaskDO updateObj = new GeoTaskDO();
        updateObj.setId(id);
        updateObj.setStatus(nextStatus);
        if (GeoTaskDO.STATUS_ACTIVE.equals(nextStatus)) {
            updateObj.setNextRunTime(LocalDateTime.now(SYSTEM_ZONE));
            updateObj.setLastErrorMessage("");
        }
        taskMapper.updateById(updateObj);
        return get(id);
    }

    @Override
    public GeoTaskRunRespVO runNow(Long id) {
        GeoTaskDO task = validateExists(id);
        return executeSingleRun(task, true);
    }

    @Override
    public List<GeoTaskRunRespVO> listRuns(Long taskId, Integer limit) {
        validateExists(taskId);
        int size = limit == null ? 30 : Math.max(1, Math.min(limit, 100));
        return BeanUtils.toBean(taskRunMapper.selectListByTaskId(taskId, size), GeoTaskRunRespVO.class);
    }

    @Override
    public int processScheduledTasks(int maxBatch) {
        if (!algorithmClient.isConfigured()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now(SYSTEM_ZONE);
        List<GeoTaskDO> dueTasks = taskMapper.selectDueActiveTasks(now, maxBatch);
        int processed = 0;
        for (GeoTaskDO task : dueTasks) {
            try {
                runAsTaskCreator(task, () -> executeSingleRun(task, false));
                processed++;
            } catch (Exception ex) {
                log.warn("[GeoTaskService] scheduled run failed for taskId={}: {}", task.getId(), ex.getMessage());
            }
        }
        return processed;
    }

    /**
     * 定时任务没有 HTTP 登录态；geo 表的 creator/updater 为 NOT NULL，不补身份会导致落库失败。
     * 以任务创建人身份执行，审计字段与算法上下文都指向真实创建人。
     */
    private void runAsTaskCreator(GeoTaskDO task, Runnable action) {
        Long creatorId = parseUserIdOrNull(task.getCreator());
        LoginUser loginUser = new LoginUser().setId(creatorId != null ? creatorId : 0L);
        try {
            // 无 HTTP 请求，不能走 SecurityFrameworkUtils.setLoginUser（它依赖 request 填充认证详情）
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(loginUser, null, Collections.emptyList()));
            action.run();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static Long parseUserIdOrNull(String raw) {
        return NumberUtil.isLong(StrUtil.trim(raw)) ? Long.valueOf(StrUtil.trim(raw)) : null;
    }

    private GeoTaskRunRespVO executeSingleRun(GeoTaskDO task, boolean throwOnError) {
        Long taskId = task.getId();
        if (!runningTaskIds.add(taskId)) {
            throw exception(TASK_ALREADY_RUNNING);
        }
        long startMillis = System.currentTimeMillis();
        LocalDateTime startedAt = LocalDateTime.now(SYSTEM_ZONE);
        GeoTaskRunDO run = new GeoTaskRunDO();
        run.setTaskId(taskId);
        run.setStatus(GeoTaskRunDO.STATUS_RUNNING);
        run.setStartedAt(startedAt);
        run.setDurationMs(0L);
        run.setErrorMessage("");
        try {
            // 1. 校验配额与草稿池
            int createdCount = task.getCreatedCount() == null ? 0 : task.getCreatedCount();
            int articleLimit = task.getArticleLimit() == null ? 10 : task.getArticleLimit();
            if (createdCount >= articleLimit) {
                throw exception(TASK_ARTICLE_LIMIT_REACHED);
            }
            int draftLimit = task.getDraftLimit() == null ? 10 : task.getDraftLimit();
            long currentDrafts = articleMapper.selectCountActiveByTaskAndDraft(taskId);
            if (currentDrafts >= draftLimit) {
                throw exception(TASK_DRAFT_LIMIT_REACHED);
            }

            // 2. 选取下一条标题
            List<GeoTitleDO> titles = titleMapper.selectList(new LambdaQueryWrapperX<GeoTitleDO>()
                    .eq(GeoTitleDO::getLibraryId, task.getTitleLibraryId())
                    .orderByAsc(GeoTitleDO::getId));
            if (CollUtil.isEmpty(titles)) {
                throw exception(TASK_TITLE_LIBRARY_EMPTY);
            }
            int cursor = task.getTitleCursor() == null ? 0 : task.getTitleCursor();
            if (cursor >= titles.size()) {
                if (Boolean.TRUE.equals(task.getIsLoop())) {
                    cursor = cursor % titles.size();
                } else {
                    throw exception(TASK_TITLE_LIBRARY_EMPTY);
                }
            }
            GeoTitleDO selectedTitle = titles.get(cursor);
            run.setTitleId(selectedTitle.getId());
            run.setTitleText(StrUtil.maxLength(StrUtil.nullToEmpty(selectedTitle.getTitle()), 255));
            taskRunMapper.insert(run);

            // 3. 收集关联知识库的算法侧编号
            List<Long> localKbIds = parseIdList(task.getKnowledgeBaseIds());
            List<Long> algoKbIds = Collections.emptyList();
            if (!localKbIds.isEmpty()) {
                algoKbIds = knowledgeBaseMapper.selectBatchIds(localKbIds).stream()
                        .map(GeoKnowledgeBaseDO::getAlgorithmKnowledgeBaseId)
                        .filter(Objects::nonNull)
                        .filter(kbId -> kbId > 0)
                        .limit(MAX_KNOWLEDGE_BASES)
                        .toList();
            }

            // 4. 解析最新模板内容并调用算法服务生成文章初稿
            String effectivePromptTemplate = task.getPromptTemplate();
            if (task.getPromptId() != null) {
                GeoPromptDO promptDO = promptMapper.selectById(task.getPromptId());
                if (promptDO != null && StrUtil.isNotBlank(promptDO.getContent())) {
                    effectivePromptTemplate = promptDO.getContent();
                }
            }
            GeoTaskAlgorithmClient.AlgorithmContext algoCtx = new GeoTaskAlgorithmClient.AlgorithmContext(
                    TenantContextHolder.getTenantId(),
                    SecurityFrameworkUtils.getLoginUserId(),
                    SecurityFrameworkUtils.getLoginUserNickname(),
                    task.getLanguage()
            );
            GeoTaskAlgorithmClient.GenerateResult generated = algorithmClient.generateArticle(
                    new GeoTaskAlgorithmClient.GenerateRequest(
                            task.getName(),
                            selectedTitle.getTitle(),
                            selectedTitle.getKeyword(),
                            algoKbIds,
                            effectivePromptTemplate,
                            task.getSystemPrompt(),
                            task.getLanguage()
                    ),
                    algoCtx
            );

            // 5. 本地图片库配图（若配置）
            String content = StrUtil.nullToEmpty(generated.content());
            String coverImage = "";
            int imgCount = task.getImageCount() == null ? 0 : Math.max(0, Math.min(5, task.getImageCount()));
            if (task.getImageLibraryId() != null && imgCount > 0) {
                List<GeoImageDO> images = imageMapper.selectList(new LambdaQueryWrapperX<GeoImageDO>()
                        .eq(GeoImageDO::getLibraryId, task.getImageLibraryId())
                        .orderByAsc(GeoImageDO::getId));
                if (!images.isEmpty()) {
                    List<GeoImageDO> picked = pickImages(images, createdCount, imgCount);
                    coverImage = StrUtil.nullToEmpty(picked.get(0).getUrl());
                    content = appendImagesIfAbsent(content, picked);
                }
            }

            // 6. 解析署名作者（任务指定或租户首个作者）
            Long resolvedAuthorId = task.getAuthorId();
            if (resolvedAuthorId == null) {
                GeoAuthorDO firstAuthor = authorMapper.selectOne(new LambdaQueryWrapperX<GeoAuthorDO>()
                        .orderByAsc(GeoAuthorDO::getId)
                        .last("LIMIT 1"));
                if (firstAuthor != null) {
                    resolvedAuthorId = firstAuthor.getId();
                }
            }

            // 7. 落库为本地内容库初稿（AI 生成文章默认待人工审核）
            String finalTitle = StrUtil.blankToDefault(StrUtil.trim(generated.title()), StrUtil.trim(selectedTitle.getTitle()));
            GeoArticleDO article = new GeoArticleDO();
            article.setTaskId(taskId);
            article.setTitleId(selectedTitle.getId());
            article.setAimonitorProjectId(task.getAimonitorProjectId());
            article.setCategoryId(task.getCategoryId());
            article.setAuthorId(resolvedAuthorId);
            article.setTitle(StrUtil.maxLength(finalTitle, 255));
            article.setSlug(normalizeSlug(generated.slug(), finalTitle));
            article.setExcerpt(StrUtil.maxLength(StrUtil.nullToEmpty(generated.excerpt()), 1000));
            article.setContent(content);
            article.setKeywords(StrUtil.maxLength(StrUtil.blankToDefault(generated.keywords(), StrUtil.nullToEmpty(selectedTitle.getKeyword())), 500));
            article.setMetaDescription(StrUtil.maxLength(StrUtil.nullToEmpty(generated.metaDescription()), 500));
            article.setCoverImage(StrUtil.maxLength(coverImage, 1024));
            article.setLanguage(StrUtil.blankToDefault(generated.language(), StrUtil.blankToDefault(task.getLanguage(), "en-US")));
            article.setContentOrigin(GeoArticleDO.ORIGIN_TASK);
            article.setStatus(GeoArticleDO.STATUS_DRAFT);
            // AI 初稿必须人工审核，不提供跳过开关
            article.setReviewStatus(GeoArticleDO.REVIEW_PENDING);
            article.setReviewNote("");
            article.setReviewedBy("");
            article.setTrashed(false);
            articleMapper.insert(article);

            // 首版修订（AI 生成）
            GeoArticleRevisionDO revision = new GeoArticleRevisionDO();
            revision.setArticleId(article.getId());
            revision.setSource(GeoArticleRevisionDO.SOURCE_AI_GENERATE);
            revision.setSummary("AI generate");
            revision.setTitle(article.getTitle());
            revision.setContent(article.getContent());
            revision.setPublishedToLibrary(false);
            articleRevisionMapper.insert(revision);

            // 8. 更新运行记录与任务状态
            LocalDateTime finishedAt = LocalDateTime.now(SYSTEM_ZONE);
            long durationMs = Math.max(0L, System.currentTimeMillis() - startMillis);
            GeoTaskRunDO runUpdate = new GeoTaskRunDO();
            runUpdate.setId(run.getId());
            runUpdate.setStatus(GeoTaskRunDO.STATUS_COMPLETED);
            runUpdate.setArticleId(article.getId());
            runUpdate.setDurationMs(durationMs);
            runUpdate.setFinishedAt(finishedAt);
            taskRunMapper.updateById(runUpdate);

            GeoTaskDO taskUpdate = new GeoTaskDO();
            taskUpdate.setId(taskId);
            taskUpdate.setCreatedCount(createdCount + 1);
            taskUpdate.setTitleCursor(cursor + 1);
            taskUpdate.setLastRunTime(finishedAt);
            int interval = task.getPublishIntervalMinutes() == null ? 60 : Math.max(1, task.getPublishIntervalMinutes());
            taskUpdate.setNextRunTime(finishedAt.plusMinutes(interval));
            taskUpdate.setLastErrorMessage("");
            if (createdCount + 1 >= articleLimit && GeoTaskDO.STATUS_ACTIVE.equals(task.getStatus())) {
                taskUpdate.setStatus(GeoTaskDO.STATUS_PAUSED);
            }
            taskMapper.updateById(taskUpdate);

            run.setStatus(GeoTaskRunDO.STATUS_COMPLETED);
            run.setArticleId(article.getId());
            run.setDurationMs(durationMs);
            run.setFinishedAt(finishedAt);
            return BeanUtils.toBean(run, GeoTaskRunRespVO.class);
        } catch (Exception ex) {
            LocalDateTime finishedAt = LocalDateTime.now(SYSTEM_ZONE);
            long durationMs = Math.max(0L, System.currentTimeMillis() - startMillis);
            String errMsg = StrUtil.maxLength(StrUtil.blankToDefault(ex.getMessage(), ex.getClass().getSimpleName()), 950);
            // 失败记录自身落库异常不能覆盖原始错误，否则任务会静默卡在“生产中”
            try {
                if (run.getId() != null) {
                    GeoTaskRunDO runUpdate = new GeoTaskRunDO();
                    runUpdate.setId(run.getId());
                    runUpdate.setStatus(GeoTaskRunDO.STATUS_FAILED);
                    runUpdate.setDurationMs(durationMs);
                    runUpdate.setErrorMessage(errMsg);
                    runUpdate.setFinishedAt(finishedAt);
                    taskRunMapper.updateById(runUpdate);
                }
                GeoTaskDO taskUpdate = new GeoTaskDO();
                taskUpdate.setId(taskId);
                taskUpdate.setLastRunTime(finishedAt);
                int interval = task.getPublishIntervalMinutes() == null ? 60 : Math.max(1, task.getPublishIntervalMinutes());
                taskUpdate.setNextRunTime(finishedAt.plusMinutes(interval));
                taskUpdate.setLastErrorMessage(errMsg);
                taskMapper.updateById(taskUpdate);
            } catch (Exception persistEx) {
                log.error("[GeoTaskService] persist failed run error for taskId={}: {}", taskId, persistEx.getMessage());
            }
            if (throwOnError) {
                throw ex;
            }
            run.setStatus(GeoTaskRunDO.STATUS_FAILED);
            run.setDurationMs(durationMs);
            run.setErrorMessage(errMsg);
            run.setFinishedAt(finishedAt);
            return BeanUtils.toBean(run, GeoTaskRunRespVO.class);
        } finally {
            runningTaskIds.remove(taskId);
        }
    }

    private List<GeoTaskRespVO> enrichList(List<GeoTaskDO> tasks) {
        if (CollUtil.isEmpty(tasks)) {
            return Collections.emptyList();
        }
        Set<Long> taskIds = tasks.stream().map(GeoTaskDO::getId).collect(Collectors.toSet());
        Set<Long> titleLibIds = tasks.stream().map(GeoTaskDO::getTitleLibraryId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> imgLibIds = tasks.stream().map(GeoTaskDO::getImageLibraryId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> authorIds = tasks.stream().map(GeoTaskDO::getAuthorId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> catIds = tasks.stream().map(GeoTaskDO::getCategoryId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, String> titleLibNames = titleLibIds.isEmpty() ? Map.of()
                : titleLibraryMapper.selectBatchIds(titleLibIds).stream()
                .collect(Collectors.toMap(GeoTitleLibraryDO::getId, GeoTitleLibraryDO::getName, (a, b) -> a));
        Map<Long, String> imgLibNames = imgLibIds.isEmpty() ? Map.of()
                : imageLibraryMapper.selectBatchIds(imgLibIds).stream()
                .collect(Collectors.toMap(GeoImageLibraryDO::getId, GeoImageLibraryDO::getName, (a, b) -> a));
        Map<Long, String> authorNames = authorIds.isEmpty() ? Map.of()
                : authorMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(GeoAuthorDO::getId, GeoAuthorDO::getName, (a, b) -> a));
        Map<Long, String> catNames = catIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(catIds).stream()
                .collect(Collectors.toMap(GeoContentCategoryDO::getId, GeoContentCategoryDO::getName, (a, b) -> a));

        Map<Long, long[]> statsMap = new HashMap<>();
        for (GeoArticleDO article : articleMapper.selectActiveByTaskIds(taskIds)) {
            if (article.getTaskId() == null) {
                continue;
            }
            long[] counts = statsMap.computeIfAbsent(article.getTaskId(), k -> new long[2]);
            if (GeoArticleDO.REVIEW_APPROVED.equals(article.getReviewStatus())) {
                counts[1]++;
            } else {
                counts[0]++;
            }
        }

        List<GeoTaskRespVO> result = new ArrayList<>(tasks.size());
        for (GeoTaskDO task : tasks) {
            GeoTaskRespVO vo = BeanUtils.toBean(task, GeoTaskRespVO.class);
            vo.setKnowledgeBaseIds(parseIdList(task.getKnowledgeBaseIds()));
            vo.setTitleLibraryName(titleLibNames.getOrDefault(task.getTitleLibraryId(), ""));
            vo.setImageLibraryName(task.getImageLibraryId() == null ? "" : imgLibNames.getOrDefault(task.getImageLibraryId(), ""));
            vo.setAuthorName(task.getAuthorId() == null ? "" : authorNames.getOrDefault(task.getAuthorId(), ""));
            vo.setCategoryName(task.getCategoryId() == null ? "" : catNames.getOrDefault(task.getCategoryId(), ""));
            long[] counts = statsMap.getOrDefault(task.getId(), new long[2]);
            vo.setDraftCount(counts[0]);
            vo.setFinalCount(counts[1]);
            vo.setRunning(runningTaskIds.contains(task.getId()));
            result.add(vo);
        }
        return result;
    }

    private void validateSaveReq(GeoTaskSaveReqVO reqVO) {
        GeoTitleLibraryDO titleLib = titleLibraryMapper.selectById(reqVO.getTitleLibraryId());
        if (titleLib == null) {
            throw exception(TITLE_LIBRARY_NOT_EXISTS);
        }
        if (reqVO.getKnowledgeBaseIds() != null && reqVO.getKnowledgeBaseIds().size() > MAX_KNOWLEDGE_BASES) {
            throw exception(TASK_TOO_MANY_KNOWLEDGE_BASES);
        }
    }

    private GeoTaskDO buildTaskEntity(GeoTaskSaveReqVO reqVO, GeoTaskDO existing) {
        GeoTaskDO task = new GeoTaskDO();
        task.setName(StrUtil.trim(reqVO.getName()));
        task.setAimonitorProjectId(reqVO.getAimonitorProjectId());
        task.setTitleLibraryId(reqVO.getTitleLibraryId());
        task.setKnowledgeBaseIds(formatIdList(reqVO.getKnowledgeBaseIds()));
        task.setImageLibraryId(reqVO.getImageLibraryId());
        task.setImageCount(reqVO.getImageCount() == null ? 1 : Math.max(0, Math.min(5, reqVO.getImageCount())));
        task.setAuthorId(reqVO.getAuthorId());
        task.setCategoryId(reqVO.getCategoryId());
        String presetKey = StrUtil.trimToEmpty(reqVO.getPromptPresetKey());
        if (StrUtil.isNotBlank(presetKey)) {
            task.setPromptId(null);
            task.setPromptPresetKey(presetKey);
        } else {
            task.setPromptId(reqVO.getPromptId());
            task.setPromptPresetKey("");
        }
        String resolvedPrompt = StrUtil.nullToEmpty(reqVO.getPromptTemplate());
        if (task.getPromptId() != null) {
            GeoPromptDO promptDO = promptMapper.selectById(task.getPromptId());
            if (promptDO != null && StrUtil.isNotBlank(promptDO.getContent())) {
                resolvedPrompt = promptDO.getContent();
            }
        }
        task.setPromptTemplate(resolvedPrompt);
        task.setSystemPrompt(StrUtil.nullToEmpty(reqVO.getSystemPrompt()));
        task.setLanguage(StrUtil.blankToDefault(StrUtil.trim(reqVO.getLanguage()), "en-US"));
        // AI 初稿必须人工审核，忽略客户端传入的开关
        task.setNeedReview(Boolean.TRUE);
        task.setPublishIntervalMinutes(reqVO.getPublishIntervalMinutes() == null ? 60 : Math.max(1, reqVO.getPublishIntervalMinutes()));
        task.setArticleLimit(reqVO.getArticleLimit() == null ? 10 : Math.max(1, reqVO.getArticleLimit()));
        task.setDraftLimit(reqVO.getDraftLimit() == null ? 10 : Math.max(1, reqVO.getDraftLimit()));
        task.setIsLoop(Boolean.TRUE.equals(reqVO.getIsLoop()));
        String status = StrUtil.trim(reqVO.getStatus());
        if (!GeoTaskDO.STATUS_ACTIVE.equals(status) && !GeoTaskDO.STATUS_PAUSED.equals(status)) {
            status = existing != null ? existing.getStatus() : GeoTaskDO.STATUS_ACTIVE;
        }
        task.setStatus(status);
        return task;
    }

    private GeoTaskDO validateExists(Long id) {
        if (id == null) {
            throw exception(TASK_NOT_EXISTS);
        }
        GeoTaskDO task = taskMapper.selectById(id);
        if (task == null) {
            throw exception(TASK_NOT_EXISTS);
        }
        return task;
    }

    private static List<Long> parseIdList(String raw) {
        if (StrUtil.isBlank(raw)) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .map(s -> {
                    try {
                        return Long.parseLong(s);
                    } catch (NumberFormatException ignored) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private static String formatIdList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return "";
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .limit(MAX_KNOWLEDGE_BASES)
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    private static List<GeoImageDO> pickImages(List<GeoImageDO> images, int offset, int count) {
        int size = images.size();
        int take = Math.min(count, size);
        List<GeoImageDO> result = new ArrayList<>(take);
        for (int i = 0; i < take; i++) {
            result.add(images.get((offset + i) % size));
        }
        return result;
    }

    private static String appendImagesIfAbsent(String content, List<GeoImageDO> images) {
        StringBuilder sb = new StringBuilder(StrUtil.nullToEmpty(content));
        List<String> toAppend = new ArrayList<>();
        for (GeoImageDO img : images) {
            if (StrUtil.isBlank(img.getUrl()) || content.contains(img.getUrl())) {
                continue;
            }
            String alt = StrUtil.blankToDefault(img.getName(), "illustration");
            toAppend.add("![" + alt + "](" + img.getUrl() + ")");
        }
        if (!toAppend.isEmpty()) {
            if (!sb.isEmpty()) {
                sb.append("\n\n");
            }
            sb.append(String.join("\n\n", toAppend));
        }
        return sb.toString();
    }

    private static String normalizeSlug(String slug, String title) {
        String raw = StrUtil.isNotBlank(slug) ? slug.trim() : title;
        String normalized = raw.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "");
        return StrUtil.maxLength(StrUtil.blankToDefault(normalized, "article"), 255);
    }

}
