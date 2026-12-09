package cn.iocoder.yudao.module.geo.service.keyword;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseGroupSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionTemplateRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionTemplateSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoQuestionPhraseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoQuestionTemplateDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoQuestionPhraseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoQuestionTemplateMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_LIBRARY_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_LIBRARY_NOT_EXISTS;

@Service
@Validated
public class GeoProjectQuestionServiceImpl implements GeoProjectQuestionService {

    private static final String KEYWORD_VAR = "关键词";
    private static final String KEYWORD_VAR_EN = "keyword";
    private static final Pattern VAR_PATTERN = Pattern.compile("\\{([^{}]+)\\}");
    private static final int MAX_KEYWORDS_PER_PREVIEW = 50;
    private static final int MAX_TITLE_LENGTH = 200;

    /** 词组类型 → 模板变量名映射（选中词组后替代同名变量展开组合） */
    private static final Map<String, String> PHRASE_TYPE_TO_VAR = Map.of(
            "region", "地域",
            "audience", "用户群体",
            "comparison", "对比对象",
            "industry", "行业",
            "reputation", "口碑",
            "scenario", "场景",
            "brand", "品牌",
            "product", "产品",
            "attribute", "属性"
    );

    private static final List<GeoQuestionTemplateRespVO> BUILT_IN_TEMPLATES = List.of(
            new GeoQuestionTemplateRespVO(null, true, "definition", "概念定义", "Definition", "concept",
                    "{关键词}是什么？", Collections.emptyList(), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "selection", "选型指南", "Selection Guide", "decision",
                    "{关键词}怎么选？", Collections.emptyList(), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "vendor", "厂商推荐", "Vendor Recommendation", "vendor",
                    "{地域?}{关键词}哪家好？", List.of("地域"), List.of("地域")),
            new GeoQuestionTemplateRespVO(null, true, "price", "价格费用", "Pricing", "price",
                    "{关键词}多少钱？", Collections.emptyList(), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "comparison", "对比评测", "Comparison", "comparison",
                    "{关键词}和{对比对象}哪个好？", List.of("对比对象"), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "scenario", "适用人群", "Audience Fit", "scenario",
                    "{用户群体}适合用{关键词}吗？", List.of("用户群体"), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "advantage", "优势特点", "Key Advantages", "feature",
                    "{关键词}有哪些优势？", Collections.emptyList(), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "faq", "避坑指南", "Buying Pitfalls", "decision",
                    "选购{关键词}要注意什么？", Collections.emptyList(), Collections.emptyList()),
            new GeoQuestionTemplateRespVO(null, true, "ranking", "品牌推荐", "Brand Ranking", "vendor",
                    "{年份?}{关键词}推荐品牌有哪些？", List.of("年份"), List.of("年份"))
    );

    @Resource
    private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource
    private GeoKeywordMapper keywordMapper;
    @Resource
    private GeoQuestionTemplateMapper questionTemplateMapper;
    @Resource
    private GeoQuestionPhraseMapper questionPhraseMapper;
    @Resource
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource
    private GeoTitleMapper titleMapper;

    @Override
    public List<GeoQuestionTemplateRespVO> getTemplates() {
        List<GeoQuestionTemplateRespVO> result = new ArrayList<>(BUILT_IN_TEMPLATES);
        List<GeoQuestionTemplateDO> customList = questionTemplateMapper.selectListOrdered();
        if (CollUtil.isNotEmpty(customList)) {
            for (GeoQuestionTemplateDO item : customList) {
                result.add(toRespVO(item));
            }
        }
        return result;
    }

    @Override
    public Long createTemplate(GeoQuestionTemplateSaveReqVO reqVO) {
        GeoQuestionTemplateDO entity = new GeoQuestionTemplateDO();
        entity.setName(StrUtil.trim(reqVO.getName()));
        entity.setCategory(StrUtil.blankToDefault(StrUtil.trim(reqVO.getCategory()), "custom"));
        entity.setPattern(StrUtil.trim(reqVO.getPattern()));
        entity.setSortOrder(0);
        questionTemplateMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateTemplate(GeoQuestionTemplateSaveReqVO reqVO) {
        if (reqVO.getId() == null) {
            return;
        }
        GeoQuestionTemplateDO update = new GeoQuestionTemplateDO();
        update.setId(reqVO.getId());
        update.setName(StrUtil.trim(reqVO.getName()));
        update.setCategory(StrUtil.blankToDefault(StrUtil.trim(reqVO.getCategory()), "custom"));
        update.setPattern(StrUtil.trim(reqVO.getPattern()));
        questionTemplateMapper.updateById(update);
    }

    @Override
    public void deleteTemplate(Long id) {
        questionTemplateMapper.deleteById(id);
    }

    @Override
    public List<GeoQuestionPhraseRespVO> getPhrases() {
        List<GeoQuestionPhraseDO> list = questionPhraseMapper.selectListOrdered();
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream()
                .map(p -> new GeoQuestionPhraseRespVO(p.getId(), p.getType(), p.getValue()))
                .toList();
    }

    @Override
    public Long createPhrase(GeoQuestionPhraseSaveReqVO reqVO) {
        GeoQuestionPhraseDO entity = new GeoQuestionPhraseDO();
        entity.setType(StrUtil.trim(reqVO.getType()));
        entity.setValue(StrUtil.trim(reqVO.getValue()));
        entity.setSortOrder(0);
        questionPhraseMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updatePhrase(GeoQuestionPhraseSaveReqVO reqVO) {
        if (reqVO.getId() == null) {
            return;
        }
        GeoQuestionPhraseDO update = new GeoQuestionPhraseDO();
        update.setId(reqVO.getId());
        update.setType(StrUtil.trim(reqVO.getType()));
        update.setValue(StrUtil.trim(reqVO.getValue()));
        questionPhraseMapper.updateById(update);
    }

    @Override
    public void deletePhrase(Long id) {
        questionPhraseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePhraseGroup(GeoQuestionPhraseGroupSaveReqVO reqVO) {
        String newType = StrUtil.trim(reqVO.getType());
        String oldType = StrUtil.trimToEmpty(reqVO.getOldType());
        // 清理旧组和目标同名组（兼容历史英文类型键）
        Set<String> typesToClear = new HashSet<>();
        typesToClear.add(newType);
        if (!oldType.isEmpty()) {
            typesToClear.add(oldType);
        }
        PHRASE_TYPE_TO_VAR.forEach((legacyKey, varName) -> {
            if (newType.equals(varName) || oldType.equals(varName)) {
                typesToClear.add(legacyKey);
            }
        });
        questionPhraseMapper.delete(new LambdaQueryWrapperX<GeoQuestionPhraseDO>()
                .in(GeoQuestionPhraseDO::getType, typesToClear));

        String[] parts = StrUtil.nullToEmpty(reqVO.getValuesText()).split("[;；]");
        Set<String> dedup = new LinkedHashSet<>();
        int order = 0;
        for (String raw : parts) {
            String val = StrUtil.trim(raw);
            if (val.isEmpty() || val.length() > 100 || !dedup.add(val)) {
                continue;
            }
            GeoQuestionPhraseDO entity = new GeoQuestionPhraseDO();
            entity.setType(newType);
            entity.setValue(val);
            entity.setSortOrder(order++);
            questionPhraseMapper.insert(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePhraseGroup(String type) {
        String target = StrUtil.trimToEmpty(type);
        if (target.isEmpty()) {
            return;
        }
        Set<String> typesToClear = new HashSet<>();
        typesToClear.add(target);
        PHRASE_TYPE_TO_VAR.forEach((legacyKey, varName) -> {
            if (target.equals(varName)) {
                typesToClear.add(legacyKey);
            }
        });
        questionPhraseMapper.delete(new LambdaQueryWrapperX<GeoQuestionPhraseDO>()
                .in(GeoQuestionPhraseDO::getType, typesToClear));
    }

    @Override
    public GeoProjectQuestionPreviewRespVO preview(GeoProjectQuestionPreviewReqVO reqVO) {
        GeoKeywordLibraryDO library = keywordLibraryMapper.selectById(reqVO.getLibraryId());
        if (library == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }

        List<GeoKeywordDO> keywords = loadKeywords(library.getId(), reqVO.getKeywordIds());
        List<GeoQuestionTemplateRespVO> selectedTemplates = resolveTemplates(reqVO.getTemplateKeys(), reqVO.getCustomPattern());
        Map<String, String> rawVars = reqVO.getVariables() == null ? Collections.emptyMap() : reqVO.getVariables();
        Map<String, String> variables = new HashMap<>();
        rawVars.forEach((k, v) -> {
            if (StrUtil.isNotBlank(k) && v != null) {
                variables.put(k.trim(), v.trim());
            }
        });

        Map<String, List<String>> phraseVarValues = loadSelectedPhraseValues(reqVO.getPhraseIds());
        // 若未手动选「年份」变量值，默认补当前年份
        if (!phraseVarValues.containsKey("年份")) {
            variables.putIfAbsent("年份", String.valueOf(Year.now().getValue()));
        }

        List<GeoProjectQuestionPreviewRespVO.Candidate> candidates = new ArrayList<>();
        Set<String> seenNormalized = new HashSet<>();
        int available = 0;
        int duplicates = 0;
        int invalid = 0;
        int index = 0;

        for (GeoKeywordDO kw : keywords) {
            String keywordText = StrUtil.trimToEmpty(kw.getName());
            if (keywordText.isEmpty()) {
                continue;
            }
            for (GeoQuestionTemplateRespVO tpl : selectedTemplates) {
                List<Map<String, String>> varCombinations = expandVariableCombinations(tpl, variables, phraseVarValues);
                for (Map<String, String> combo : varCombinations) {
                    RenderResult rendered = renderTemplate(tpl, keywordText, combo);
                    String text = rendered.text;
                    int length = text.length();
                    boolean valid = rendered.missingVariables.isEmpty() && length > 0 && length <= MAX_TITLE_LENGTH;
                    String normKey = text.toLowerCase(Locale.ROOT);
                    boolean duplicate = valid && !seenNormalized.add(normKey);

                    if (!valid) {
                        invalid++;
                    } else if (duplicate) {
                        duplicates++;
                    } else {
                        available++;
                    }

                    candidates.add(new GeoProjectQuestionPreviewRespVO.Candidate(
                            index++,
                            keywordText,
                            tpl.getKey(),
                            tpl.getName(),
                            text,
                            length,
                            valid,
                            duplicate,
                            rendered.missingVariables
                    ));
                }
            }
        }

        GeoProjectQuestionPreviewRespVO.Stats stats = new GeoProjectQuestionPreviewRespVO.Stats(
                candidates.size(), available, duplicates, invalid);
        return new GeoProjectQuestionPreviewRespVO(stats, candidates);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoProjectQuestionConfirmRespVO confirm(GeoProjectQuestionConfirmReqVO reqVO) {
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

        List<GeoProjectQuestionConfirmReqVO.Item> validItems = new ArrayList<>();
        Set<String> seen = new HashSet<>(existingNormalized);
        for (GeoProjectQuestionConfirmReqVO.Item item : reqVO.getItems()) {
            String title = StrUtil.trimToEmpty(item.getTitle());
            if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
                continue;
            }
            if (seen.add(title.toLowerCase(Locale.ROOT))) {
                GeoProjectQuestionConfirmReqVO.Item clean = new GeoProjectQuestionConfirmReqVO.Item();
                clean.setTitle(title);
                clean.setKeyword(StrUtil.trimToNull(item.getKeyword()));
                clean.setTemplateKey(StrUtil.trimToNull(item.getTemplateKey()));
                validItems.add(clean);
            }
        }

        Long finalLibraryId;
        if (targetLibrary != null) {
            finalLibraryId = targetLibrary.getId();
        } else {
            String libName = StrUtil.blankToDefault(StrUtil.trim(reqVO.getTitleLibraryName()), keywordLibrary.getName());
            GeoTitleLibraryDO titleLibrary = new GeoTitleLibraryDO();
            titleLibrary.setName(libName);
            titleLibrary.setDescription("");
            titleLibrary.setSource("question_template");
            titleLibrary.setAimonitorProjectId(keywordLibrary.getAimonitorProjectId());
            titleLibrary.setKeywordLibraryId(keywordLibrary.getId());
            titleLibrary.setIsAiGenerated(false);
            titleLibrary.setTitleCount(validItems.size());
            titleLibraryMapper.insert(titleLibrary);
            finalLibraryId = titleLibrary.getId();
        }

        for (GeoProjectQuestionConfirmReqVO.Item item : validItems) {
            GeoTitleDO titleDO = new GeoTitleDO();
            titleDO.setLibraryId(finalLibraryId);
            titleDO.setTitle(item.getTitle());
            titleDO.setIsAiGenerated(false);
            titleDO.setTemplateType(GeoTitleDO.TEMPLATE_TYPE_COMMON_QUESTION);
            titleDO.setTemplateKey(item.getTemplateKey());
            titleDO.setKeyword(item.getKeyword());
            titleMapper.insert(titleDO);
        }

        if (targetLibrary != null && !validItems.isEmpty()) {
            Long totalCount = titleMapper.selectCount(
                    new LambdaQueryWrapperX<GeoTitleDO>().eq(GeoTitleDO::getLibraryId, finalLibraryId));
            GeoTitleLibraryDO update = new GeoTitleLibraryDO();
            update.setId(finalLibraryId);
            update.setTitleCount(totalCount == null ? validItems.size() : totalCount.intValue());
            titleLibraryMapper.updateById(update);
        }

        return new GeoProjectQuestionConfirmRespVO(finalLibraryId, validItems.size());
    }

    private Map<String, List<String>> loadSelectedPhraseValues(List<Long> phraseIds) {
        if (CollUtil.isEmpty(phraseIds)) {
            return Collections.emptyMap();
        }
        List<GeoQuestionPhraseDO> list = questionPhraseMapper.selectBatchIds(phraseIds);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (GeoQuestionPhraseDO p : list) {
            String rawType = StrUtil.trimToEmpty(p.getType());
            String varName = PHRASE_TYPE_TO_VAR.getOrDefault(rawType, rawType);
            String val = StrUtil.trimToEmpty(p.getValue());
            if (!varName.isEmpty() && !val.isEmpty()) {
                result.computeIfAbsent(varName, k -> new ArrayList<>()).add(val);
            }
        }
        return result;
    }

    /** 选中词组时按同名变量做笛卡尔积展开 */
    private List<Map<String, String>> expandVariableCombinations(
            GeoQuestionTemplateRespVO tpl,
            Map<String, String> baseVars,
            Map<String, List<String>> phraseVarValues) {
        List<Map<String, String>> combos = new ArrayList<>();
        combos.add(new HashMap<>(baseVars));
        if (CollUtil.isEmpty(tpl.getVariables()) || phraseVarValues.isEmpty()) {
            return combos;
        }
        for (String varName : tpl.getVariables()) {
            List<String> values = phraseVarValues.get(varName);
            if (CollUtil.isEmpty(values)) {
                continue;
            }
            List<Map<String, String>> next = new ArrayList<>();
            for (Map<String, String> prev : combos) {
                for (String v : values) {
                    Map<String, String> copy = new HashMap<>(prev);
                    copy.put(varName, v);
                    next.add(copy);
                }
            }
            combos = next;
        }
        return combos;
    }

    private GeoQuestionTemplateRespVO toRespVO(GeoQuestionTemplateDO item) {
        return new GeoQuestionTemplateRespVO(
                item.getId(),
                false,
                "custom:" + item.getId(),
                item.getName(),
                item.getName(),
                StrUtil.blankToDefault(item.getCategory(), "custom"),
                item.getPattern(),
                extractVariables(item.getPattern()),
                extractOptionalVariables(item.getPattern())
        );
    }

    private List<GeoKeywordDO> loadKeywords(Long libraryId, List<Long> keywordIds) {
        List<GeoKeywordDO> all = keywordMapper.selectList(new LambdaQueryWrapperX<GeoKeywordDO>()
                .eq(GeoKeywordDO::getLibraryId, libraryId)
                .inIfPresent(GeoKeywordDO::getId, CollUtil.isEmpty(keywordIds) ? null : keywordIds)
                .orderByAsc(GeoKeywordDO::getId));
        if (all.size() > MAX_KEYWORDS_PER_PREVIEW) {
            return all.subList(0, MAX_KEYWORDS_PER_PREVIEW);
        }
        return all;
    }

    private List<GeoQuestionTemplateRespVO> resolveTemplates(List<String> templateKeys, String customPattern) {
        Map<String, GeoQuestionTemplateRespVO> byKey = new LinkedHashMap<>();
        for (GeoQuestionTemplateRespVO tpl : getTemplates()) {
            byKey.put(tpl.getKey(), tpl);
        }
        List<GeoQuestionTemplateRespVO> result = new ArrayList<>();
        if (CollUtil.isNotEmpty(templateKeys)) {
            for (String key : templateKeys) {
                GeoQuestionTemplateRespVO tpl = byKey.get(key);
                if (tpl != null) {
                    result.add(tpl);
                }
            }
        }
        String custom = StrUtil.trimToEmpty(customPattern);
        if (!custom.isEmpty()) {
            List<String> vars = extractVariables(custom);
            result.add(new GeoQuestionTemplateRespVO(null, false, "custom", "自定义模板", "Custom Template",
                    "custom", custom, vars, Collections.emptyList()));
        }
        return result;
    }

    private List<String> extractVariables(String pattern) {
        Set<String> vars = new LinkedHashSet<>();
        Matcher matcher = VAR_PATTERN.matcher(pattern);
        while (matcher.find()) {
            String raw = matcher.group(1).trim();
            String name = raw.endsWith("?") ? raw.substring(0, raw.length() - 1).trim() : raw;
            if (!name.isEmpty() && !KEYWORD_VAR.equals(name) && !KEYWORD_VAR_EN.equalsIgnoreCase(name)) {
                vars.add(name);
            }
        }
        return new ArrayList<>(vars);
    }

    private List<String> extractOptionalVariables(String pattern) {
        Set<String> optional = new LinkedHashSet<>();
        Matcher matcher = VAR_PATTERN.matcher(pattern);
        while (matcher.find()) {
            String raw = matcher.group(1).trim();
            if (raw.endsWith("?")) {
                String name = raw.substring(0, raw.length() - 1).trim();
                if (!name.isEmpty() && !KEYWORD_VAR.equals(name) && !KEYWORD_VAR_EN.equalsIgnoreCase(name)) {
                    optional.add(name);
                }
            }
        }
        return new ArrayList<>(optional);
    }

    private RenderResult renderTemplate(GeoQuestionTemplateRespVO tpl, String keyword, Map<String, String> variables) {
        Set<String> optionalSet = tpl.getOptionalVariables() == null
                ? Collections.emptySet()
                : new HashSet<>(tpl.getOptionalVariables());
        List<String> missing = new ArrayList<>();
        Matcher matcher = VAR_PATTERN.matcher(tpl.getPattern());
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String raw = matcher.group(1).trim();
            boolean inlineOptional = raw.endsWith("?");
            String varName = inlineOptional ? raw.substring(0, raw.length() - 1).trim() : raw;
            String replacement;
            if (KEYWORD_VAR.equals(varName) || KEYWORD_VAR_EN.equalsIgnoreCase(varName)) {
                replacement = keyword;
            } else {
                String val = variables.get(varName);
                if (StrUtil.isNotBlank(val)) {
                    replacement = val;
                } else if (inlineOptional || optionalSet.contains(varName)) {
                    replacement = "";
                } else {
                    missing.add(varName);
                    replacement = matcher.group(0);
                }
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        String text = sb.toString().replaceAll("\\s+", " ").trim();
        return new RenderResult(text, missing);
    }

    private record RenderResult(String text, List<String> missingVariables) {}

}
