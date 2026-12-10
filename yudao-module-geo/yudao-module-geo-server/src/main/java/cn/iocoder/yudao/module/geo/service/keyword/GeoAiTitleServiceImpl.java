package cn.iocoder.yudao.module.geo.service.keyword;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleQuestionOptionRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.service.keyword.algorithm.GeoAiTitleAlgorithmClient;
import jakarta.annotation.Resource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_LIBRARY_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_LIBRARY_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_NOT_EXISTS;

/**
 * GEO AI 批量生成标题 Service 实现类（对接 fz-content 算法服务）。
 */
@Service
public class GeoAiTitleServiceImpl implements GeoAiTitleService {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_CANDIDATES = 50;
    private static final DateTimeFormatter DATE_SUFFIX = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Resource
    private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource
    private GeoKeywordMapper keywordMapper;
    @Resource
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource
    private GeoTitleMapper titleMapper;
    @Resource
    private GeoAiTitleAlgorithmClient algorithmClient;

    @Override
    public List<GeoAiTitleQuestionOptionRespVO> getQuestionOptions(Long libraryId) {
        Long projectId = null;
        if (libraryId != null) {
            GeoKeywordLibraryDO library = keywordLibraryMapper.selectById(libraryId);
            if (library != null) {
                projectId = library.getAimonitorProjectId();
            }
        }
        List<Long> matchedLibraryIds = null;
        if (projectId != null) {
            List<GeoTitleLibraryDO> projectLibs = titleLibraryMapper.selectList(
                    new LambdaQueryWrapperX<GeoTitleLibraryDO>()
                            .eq(GeoTitleLibraryDO::getAimonitorProjectId, projectId));
            matchedLibraryIds = projectLibs.stream().map(GeoTitleLibraryDO::getId).collect(Collectors.toList());
            if (matchedLibraryIds.isEmpty()) {
                return List.of();
            }
        }
        LambdaQueryWrapperX<GeoTitleDO> wrapper = new LambdaQueryWrapperX<GeoTitleDO>()
                .eq(GeoTitleDO::getTemplateType, GeoTitleDO.TEMPLATE_TYPE_COMMON_QUESTION)
                .inIfPresent(GeoTitleDO::getLibraryId, matchedLibraryIds)
                .orderByDesc(GeoTitleDO::getId)
                .last("LIMIT 200");
        return titleMapper.selectList(wrapper).stream()
                .map(t -> new GeoAiTitleQuestionOptionRespVO(t.getId(), t.getTitle()))
                .collect(Collectors.toList());
    }

    @Override
    public GeoAiTitlePreviewRespVO preview(GeoAiTitlePreviewReqVO reqVO) {
        GeoKeywordLibraryDO library = keywordLibraryMapper.selectById(reqVO.getLibraryId());
        if (library == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }

        List<Long> uniqueIds = reqVO.getKeywordIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .limit(MAX_CANDIDATES)
                .collect(Collectors.toList());
        List<GeoKeywordDO> keywords = keywordMapper.selectByIds(uniqueIds).stream()
                .filter(kw -> Objects.equals(kw.getLibraryId(), library.getId()))
                .sorted(java.util.Comparator.comparing(GeoKeywordDO::getId))
                .collect(Collectors.toList());
        if (keywords.isEmpty()) {
            throw exception(KEYWORD_NOT_EXISTS);
        }

        Set<String> keywordTexts = new LinkedHashSet<>();
        for (GeoKeywordDO kw : keywords) {
            String text = StrUtil.trimToEmpty(kw.getName());
            if (!text.isEmpty()) {
                keywordTexts.add(text);
            }
        }
        if (keywordTexts.isEmpty()) {
            throw exception(KEYWORD_NOT_EXISTS);
        }

        // 若选了关联来源问题，将其作为上下文注入 customPrompt 传给算法
        String effectivePrompt = StrUtil.trimToEmpty(reqVO.getCustomPrompt());
        if (reqVO.getQuestionTitleId() != null) {
            GeoTitleDO question = titleMapper.selectById(reqVO.getQuestionTitleId());
            if (question == null) {
                throw exception(TITLE_NOT_EXISTS);
            }
            String qText = StrUtil.trimToEmpty(question.getTitle());
            if (!qText.isEmpty()) {
                String prefix = "Source question context: " + qText;
                effectivePrompt = effectivePrompt.isEmpty() ? prefix : (prefix + "\n" + effectivePrompt);
                effectivePrompt = StrUtil.maxLength(effectivePrompt, 2000);
            }
        }

        int titleCount = reqVO.getTitleCount() != null
                ? Math.max(1, Math.min(MAX_CANDIDATES, reqVO.getTitleCount())) : 20;
        String titleStyle = StrUtil.blankToDefault(StrUtil.trim(reqVO.getTitleStyle()), "seo");
        String language = StrUtil.trimToNull(reqVO.getLanguage());
        String contentLanguage = language != null ? language : resolveConsoleLanguage();

        GeoAiTitleAlgorithmClient.PreviewResult algoResult = algorithmClient.previewAiTitles(
                new GeoAiTitleAlgorithmClient.PreviewRequest(
                        library.getName(),
                        new ArrayList<>(keywordTexts),
                        titleCount,
                        titleStyle,
                        effectivePrompt,
                        language
                ),
                new GeoAiTitleAlgorithmClient.AlgorithmContext(
                        TenantContextHolder.getTenantId(),
                        SecurityFrameworkUtils.getLoginUserId(),
                        resolveAdminName(),
                        contentLanguage
                )
        );

        List<GeoAiTitlePreviewRespVO.Candidate> candidates = new ArrayList<>();
        Set<String> seenNormalized = new HashSet<>();
        int available = 0;
        int duplicates = 0;
        int invalid = 0;
        int index = 0;

        List<GeoAiTitleAlgorithmClient.PreviewCandidate> rawList = algoResult != null && algoResult.candidates() != null
                ? algoResult.candidates() : List.of();
        for (GeoAiTitleAlgorithmClient.PreviewCandidate raw : rawList) {
            if (candidates.size() >= MAX_CANDIDATES) {
                break;
            }
            String text = StrUtil.trimToEmpty(raw.text());
            String kw = StrUtil.trimToEmpty(raw.keyword());
            int length = text.length();
            boolean valid = length > 0 && length <= MAX_TITLE_LENGTH;
            boolean duplicate = valid && !seenNormalized.add(text.toLowerCase(Locale.ROOT));

            if (!valid) {
                invalid++;
            } else if (duplicate) {
                duplicates++;
            } else {
                available++;
            }
            candidates.add(new GeoAiTitlePreviewRespVO.Candidate(
                    index++, text, kw, length, valid, duplicate));
        }

        GeoAiTitlePreviewRespVO.Stats stats = new GeoAiTitlePreviewRespVO.Stats(
                candidates.size(), available, duplicates, invalid);
        return new GeoAiTitlePreviewRespVO(
                library.getId(),
                library.getName(),
                algoResult != null && StrUtil.isNotBlank(algoResult.language()) ? algoResult.language() : contentLanguage,
                algoResult != null && algoResult.fallbackUsed(),
                stats,
                candidates
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoAiTitleConfirmRespVO confirm(GeoAiTitleConfirmReqVO reqVO) {
        GeoKeywordLibraryDO keywordLibrary = keywordLibraryMapper.selectById(reqVO.getLibraryId());
        if (keywordLibrary == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }

        Set<String> existingNormalized = new HashSet<>();
        Long targetLibraryId = reqVO.getTargetTitleLibraryId();
        GeoTitleLibraryDO targetLibrary = null;
        if (targetLibraryId != null) {
            targetLibrary = titleLibraryMapper.selectById(targetLibraryId);
            if (targetLibrary == null) {
                throw exception(TITLE_LIBRARY_NOT_EXISTS);
            }
            List<GeoTitleDO> existingTitles = titleMapper.selectList(
                    new LambdaQueryWrapperX<GeoTitleDO>().eq(GeoTitleDO::getLibraryId, targetLibraryId));
            for (GeoTitleDO t : existingTitles) {
                if (StrUtil.isNotBlank(t.getTitle())) {
                    existingNormalized.add(t.getTitle().trim().toLowerCase(Locale.ROOT));
                }
            }
        }

        List<GeoAiTitleConfirmReqVO.Item> validItems = new ArrayList<>();
        Set<String> seen = new HashSet<>(existingNormalized);
        for (GeoAiTitleConfirmReqVO.Item item : reqVO.getItems()) {
            String title = StrUtil.trimToEmpty(item.getTitle());
            if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
                continue;
            }
            if (seen.add(title.toLowerCase(Locale.ROOT))) {
                GeoAiTitleConfirmReqVO.Item clean = new GeoAiTitleConfirmReqVO.Item();
                clean.setTitle(title);
                clean.setKeyword(StrUtil.trimToNull(item.getKeyword()));
                validItems.add(clean);
            }
        }

        Long finalLibraryId;
        if (targetLibrary != null) {
            finalLibraryId = targetLibrary.getId();
        } else {
            String defaultName = StrUtil.maxLength(
                    keywordLibrary.getName() + "-AI-" + LocalDate.now().format(DATE_SUFFIX), 100);
            String libName = StrUtil.blankToDefault(StrUtil.trim(reqVO.getTitleLibraryName()), defaultName);
            GeoTitleLibraryDO titleLibrary = new GeoTitleLibraryDO();
            titleLibrary.setName(libName);
            titleLibrary.setDescription("");
            titleLibrary.setSource("ai_generated");
            titleLibrary.setAimonitorProjectId(keywordLibrary.getAimonitorProjectId());
            titleLibrary.setKeywordLibraryId(keywordLibrary.getId());
            titleLibrary.setIsAiGenerated(true);
            titleLibrary.setTitleCount(validItems.size());
            titleLibraryMapper.insert(titleLibrary);
            finalLibraryId = titleLibrary.getId();
        }

        if (CollUtil.isNotEmpty(validItems)) {
            for (GeoAiTitleConfirmReqVO.Item item : validItems) {
                GeoTitleDO titleDO = new GeoTitleDO();
                titleDO.setLibraryId(finalLibraryId);
                titleDO.setTitle(item.getTitle());
                titleDO.setKeyword(item.getKeyword());
                titleDO.setIsAiGenerated(true);
                titleDO.setTemplateType(null);
                titleDO.setTemplateKey(null);
                titleMapper.insert(titleDO);
            }
        }

        long totalLong = titleMapper.selectCount(
                new LambdaQueryWrapperX<GeoTitleDO>().eq(GeoTitleDO::getLibraryId, finalLibraryId));
        int totalTitles = (int) totalLong;
        GeoTitleLibraryDO countPatch = new GeoTitleLibraryDO();
        countPatch.setId(finalLibraryId);
        countPatch.setTitleCount(totalTitles);
        titleLibraryMapper.updateById(countPatch);

        int skipped = Math.max(0, reqVO.getItems().size() - validItems.size());
        return new GeoAiTitleConfirmRespVO(finalLibraryId, validItems.size(), skipped, totalTitles);
    }

    private static String resolveConsoleLanguage() {
        Locale locale = LocaleContextHolder.getLocale();
        if (locale != null && "zh".equalsIgnoreCase(locale.getLanguage())) {
            return "zh-CN";
        }
        return "en-US";
    }

    private static String resolveAdminName() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return userId != null ? "user-" + userId : "admin";
    }

}
