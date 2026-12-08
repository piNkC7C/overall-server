package cn.iocoder.yudao.module.aimonitor.service.project;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectCreateReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectPageReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectUpdateReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorPreflightReqVO;
import cn.iocoder.yudao.module.aimonitor.dal.dataobject.project.AimonitorProjectDO;
import cn.iocoder.yudao.module.aimonitor.dal.mysql.project.AimonitorProjectMapper;
import cn.iocoder.yudao.module.aimonitor.framework.algorithm.MonitorAlgorithmClient;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.ALGORITHM_PROJECT_ID_MISSING;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.PROJECT_ALREADY_EXISTS;
import static cn.iocoder.yudao.module.aimonitor.enums.ErrorCodeConstants.PROJECT_NOT_EXISTS;

@Service
@Validated
public class AimonitorProjectServiceImpl implements AimonitorProjectService {

    @Resource
    private AimonitorProjectMapper projectMapper;
    @Resource
    private MonitorAlgorithmClient algorithmClient;

    @Override
    public Long createProject(AimonitorProjectCreateReqVO createReqVO) {
        assertProjectKeyAvailable(createReqVO.getBrandName(), createReqVO.getWebsite(), createReqVO.getCountry());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("brand_name", createReqVO.getBrandName());
        putIfNotBlank(body, "website", createReqVO.getWebsite());
        putIfNotBlank(body, "name", createReqVO.getName());
        putIfNotBlank(body, "country", createReqVO.getCountry());
        // null = 按国家自动匹配；空白串也按 null 转发
        if (createReqVO.getQueryLanguage() != null) {
            body.put("query_language", StrUtil.isBlank(createReqVO.getQueryLanguage())
                    ? null : createReqVO.getQueryLanguage().trim());
        }
        putIfNotBlank(body, "report_language", createReqVO.getReportLanguage());
        if (CollUtil.isNotEmpty(createReqVO.getPlatforms())) {
            body.put("platforms", createReqVO.getPlatforms());
        }
        putIfNotBlank(body, "category", createReqVO.getCategory());
        putIfNotBlank(body, "business_type", createReqVO.getBusinessType());
        putIfNotBlank(body, "service_area", createReqVO.getServiceArea());
        if (CollUtil.isNotEmpty(createReqVO.getOfficialDomains())) {
            body.put("official_domains", createReqVO.getOfficialDomains());
        }
        if (CollUtil.isNotEmpty(createReqVO.getAliases())) {
            body.put("aliases", createReqVO.getAliases());
        }
        if (CollUtil.isNotEmpty(createReqVO.getSeedCompetitors())) {
            body.put("seed_competitors", createReqVO.getSeedCompetitors());
        }
        if (CollUtil.isNotEmpty(createReqVO.getKeywords())) {
            body.put("keywords", createReqVO.getKeywords());
        }
        putIfNotBlank(body, "summary", createReqVO.getSummary());
        body.put("start_scan", createReqVO.getStartScan() == null || createReqVO.getStartScan());

        JsonNode resp = algorithmClient.createProject(body);
        JsonNode projectNode = resp.get("project") != null && !resp.get("project").isNull()
                ? resp.get("project") : resp;
        String algorithmProjectId = JsonUtils.getText(projectNode, "id");
        if (StrUtil.isBlank(algorithmProjectId)) {
            throw exception(ALGORITHM_PROJECT_ID_MISSING);
        }

        AimonitorProjectDO row = new AimonitorProjectDO();
        row.setAlgorithmProjectId(algorithmProjectId);
        row.setName(firstNonBlank(JsonUtils.getText(projectNode, "name"), createReqVO.getBrandName()));
        row.setBrandName(firstNonBlank(JsonUtils.getText(projectNode, "brand_name"), createReqVO.getBrandName()));
        row.setWebsite(firstNonBlank(JsonUtils.getText(projectNode, "website"), createReqVO.getWebsite()));
        row.setCountry(firstNonBlank(JsonUtils.getText(projectNode, "country"), createReqVO.getCountry()));
        row.setStatus(firstNonBlank(JsonUtils.getText(projectNode, "status"), "active"));
        row.setCategory(firstNonBlank(JsonUtils.getText(projectNode, "category"), createReqVO.getCategory()));
        row.setBusinessType(firstNonBlank(JsonUtils.getText(projectNode, "business_type"), createReqVO.getBusinessType()));
        row.setPlatforms(joinPlatforms(projectNode.get("platforms"), createReqVO.getPlatforms()));
        row.setScanCount(0);
        row.setLastScanAt(null);
        row.setRemark(createReqVO.getRemark());
        projectMapper.insert(row);
        return row.getId();
    }

    @Override
    public void updateProject(AimonitorProjectUpdateReqVO updateReqVO) {
        AimonitorProjectDO exists = validateExists(updateReqVO.getId());
        Map<String, Object> body = new LinkedHashMap<>();
        putIfNotBlank(body, "name", updateReqVO.getName());
        putIfNotBlank(body, "brand_name", updateReqVO.getBrandName());
        putIfNotBlank(body, "website", updateReqVO.getWebsite());
        putIfNotBlank(body, "country", updateReqVO.getCountry());
        if (updateReqVO.getQueryLanguage() != null) {
            body.put("query_language", StrUtil.isBlank(updateReqVO.getQueryLanguage())
                    ? null : updateReqVO.getQueryLanguage().trim());
        }
        putIfNotBlank(body, "report_language", updateReqVO.getReportLanguage());
        putIfNotBlank(body, "business_type", updateReqVO.getBusinessType());
        putIfNotBlank(body, "category", updateReqVO.getCategory());
        putIfNotBlank(body, "service_area", updateReqVO.getServiceArea());
        if (updateReqVO.getOfficialDomains() != null) {
            body.put("official_domains", updateReqVO.getOfficialDomains());
        }
        if (updateReqVO.getAliases() != null) {
            body.put("aliases", updateReqVO.getAliases());
        }
        if (updateReqVO.getSeedCompetitors() != null) {
            body.put("seed_competitors", updateReqVO.getSeedCompetitors());
        }
        if (updateReqVO.getKeywords() != null) {
            body.put("keywords", updateReqVO.getKeywords());
        }
        if (CollUtil.isNotEmpty(updateReqVO.getPlatforms())) {
            body.put("platforms", updateReqVO.getPlatforms());
        }
        putIfNotBlank(body, "status", updateReqVO.getStatus());
        if (!body.isEmpty()) {
            JsonNode projectNode = algorithmClient.patchProject(exists.getAlgorithmProjectId(), body);
            applyProjectNode(exists, projectNode);
        }
        if (updateReqVO.getRemark() != null) {
            exists.setRemark(updateReqVO.getRemark());
        }
        projectMapper.updateById(exists);
    }

    @Override
    public void deleteProject(Long id) {
        AimonitorProjectDO exists = validateExists(id);
        // 必须先归档算法侧：失败则整单失败，避免本地已删、算法仍占用品牌唯一键
        algorithmClient.patchProject(exists.getAlgorithmProjectId(), Map.of("status", "archived"));
        projectMapper.deleteById(id);
    }

    @Override
    public AimonitorProjectDO getProject(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<AimonitorProjectDO> getProjectPage(AimonitorProjectPageReqVO pageReqVO) {
        return projectMapper.selectPage(pageReqVO, getLoginUserId());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object> getProjectSummary(Integer limit) {
        Long userId = getLoginUserId();
        List<AimonitorProjectDO> locals = projectMapper.selectListByCreator(userId);
        if (CollUtil.isEmpty(locals)) {
            return List.of();
        }
        Map<String, AimonitorProjectDO> byAlgoId = new LinkedHashMap<>();
        for (AimonitorProjectDO row : locals) {
            if (StrUtil.isNotBlank(row.getAlgorithmProjectId())) {
                byAlgoId.put(row.getAlgorithmProjectId(), row);
            }
        }
        if (byAlgoId.isEmpty()) {
            return List.of();
        }

        JsonNode algoSummary = algorithmClient.getProjectsSummary(limit != null ? limit : 50);
        if (algoSummary == null || !algoSummary.isArray()) {
            return List.of();
        }

        List<Object> result = new ArrayList<>();
        for (JsonNode item : algoSummary) {
            JsonNode projectNode = item.get("project");
            String algoId = projectNode == null ? null : JsonUtils.getText(projectNode, "id");
            AimonitorProjectDO local = algoId == null ? null : byAlgoId.get(algoId);
            if (local == null) {
                continue;
            }
            Map<String, Object> copied = JsonUtils.parseObject(item.toString(), Map.class);
            if (copied == null) {
                continue;
            }
            Object projectObj = copied.get("project");
            if (projectObj instanceof Map<?, ?> projectMapRaw) {
                Map<String, Object> projectMap = new LinkedHashMap<>();
                for (Map.Entry<?, ?> e : projectMapRaw.entrySet()) {
                    projectMap.put(String.valueOf(e.getKey()), e.getValue());
                }
                projectMap.put("id", local.getId());
                projectMap.put("algorithm_project_id", algoId);
                copied.put("project", projectMap);
            }
            copied.put("local_id", local.getId());
            result.add(copied);
            // 顺带用算法侧状态回写本地（轻量）
            applyProjectNode(local, projectNode);
            JsonNode latestScan = item.get("latest_scan");
            if (latestScan != null && !latestScan.isNull()) {
                LocalDateTime completed = parseTime(JsonUtils.getText(latestScan, "completed_at"));
                if (completed != null) {
                    local.setLastScanAt(completed);
                }
            }
            projectMapper.updateById(local);
        }
        return result;
    }

    @Override
    public JsonNode preflight(AimonitorPreflightReqVO reqVO) {
        assertProjectKeyAvailable(reqVO.getBrandName(), reqVO.getWebsite(), reqVO.getCountry());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("website", reqVO.getWebsite());
        putIfNotBlank(body, "brand_name", reqVO.getBrandName());
        putIfNotBlank(body, "country", reqVO.getCountry());
        body.put("language", AlgorithmHttpClient.resolveXLanguage());
        return algorithmClient.preflight(body);
    }

    @Override
    public JsonNode getOverview(Long id) {
        AimonitorProjectDO project = validateExists(id);
        JsonNode overview = algorithmClient.getOverview(project.getAlgorithmProjectId());
        syncFromOverview(project, overview);
        return overview;
    }

    @Override
    public JsonNode listScans(Long id, Integer limit) {
        return algorithmClient.listScans(validateExists(id).getAlgorithmProjectId(), limit);
    }

    @Override
    public JsonNode createScan(Long id, Map<String, Object> body) {
        return algorithmClient.createScan(validateExists(id).getAlgorithmProjectId(),
                body != null ? body : Map.of());
    }

    @Override
    public JsonNode getScan(Long id, String scanId) {
        return algorithmClient.getScan(validateExists(id).getAlgorithmProjectId(), scanId);
    }

    @Override
    public JsonNode getReport(Long id, String scanId) {
        return algorithmClient.getReport(validateExists(id).getAlgorithmProjectId(), scanId);
    }

    @Override
    public JsonNode getSchedule(Long id) {
        return algorithmClient.getSchedule(validateExists(id).getAlgorithmProjectId());
    }

    @Override
    public JsonNode putSchedule(Long id, Map<String, Object> body) {
        return algorithmClient.putSchedule(validateExists(id).getAlgorithmProjectId(), body);
    }

    @Override
    public JsonNode listPanels(Long id) {
        return algorithmClient.listPanels(validateExists(id).getAlgorithmProjectId());
    }

    @Override
    public JsonNode generateQuestions(Long id, Map<String, Object> body) {
        return algorithmClient.generateQuestions(validateExists(id).getAlgorithmProjectId(),
                body != null ? body : Map.of());
    }

    @Override
    public JsonNode saveActivePanel(Long id, Map<String, Object> body) {
        return algorithmClient.saveActivePanel(validateExists(id).getAlgorithmProjectId(), body);
    }

    @Override
    public JsonNode refreshFacts(Long id) {
        return algorithmClient.refreshFacts(validateExists(id).getAlgorithmProjectId());
    }

    private AimonitorProjectDO validateExists(Long id) {
        AimonitorProjectDO project = projectMapper.selectById(id);
        if (project == null) {
            throw exception(PROJECT_NOT_EXISTS);
        }
        Long userId = getLoginUserId();
        if (userId == null || !Objects.equals(String.valueOf(userId), project.getCreator())) {
            throw exception(PROJECT_NOT_EXISTS);
        }
        return project;
    }

    private void assertProjectKeyAvailable(String brandName, String website, String country) {
        if (StrUtil.isBlank(brandName) || StrUtil.isBlank(website)) {
            return;
        }
        String brand = brandName.trim();
        String websiteKey = normalizeWebsiteKey(website);
        if (StrUtil.isBlank(websiteKey)) {
            return;
        }
        String countryKey = normalizeCountry(country);
        List<AimonitorProjectDO> candidates = projectMapper.selectListByBrandName(brand);
        for (AimonitorProjectDO row : candidates) {
            if (!countryKey.equalsIgnoreCase(normalizeCountry(row.getCountry()))) {
                continue;
            }
            if (websiteKey.equals(normalizeWebsiteKey(row.getWebsite()))) {
                throw exception(PROJECT_ALREADY_EXISTS);
            }
        }
    }

    private static String normalizeCountry(String country) {
        return StrUtil.blankToDefault(StrUtil.trim(country), "US");
    }

    private static String normalizeWebsiteKey(String website) {
        if (StrUtil.isBlank(website)) {
            return "";
        }
        String raw = website.trim();
        try {
            java.net.URI uri = java.net.URI.create(raw.contains("://") ? raw : "https://" + raw);
            String host = StrUtil.blankToDefault(uri.getHost(), "");
            if (host.regionMatches(true, 0, "www.", 0, 4)) {
                host = host.substring(4);
            }
            String path = StrUtil.blankToDefault(uri.getPath(), "");
            while (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }
            if ("/".equals(path)) {
                path = "";
            }
            return (host + path).toLowerCase();
        } catch (Exception ignored) {
            String fallback = raw.toLowerCase();
            if (fallback.startsWith("https://")) {
                fallback = fallback.substring(8);
            } else if (fallback.startsWith("http://")) {
                fallback = fallback.substring(7);
            }
            if (fallback.startsWith("www.")) {
                fallback = fallback.substring(4);
            }
            while (fallback.endsWith("/") && fallback.length() > 1) {
                fallback = fallback.substring(0, fallback.length() - 1);
            }
            return fallback;
        }
    }

    private void syncFromOverview(AimonitorProjectDO local, JsonNode overview) {
        JsonNode projectNode = overview.get("project");
        if (projectNode == null || projectNode.isNull()) {
            return;
        }
        applyProjectNode(local, projectNode);
        JsonNode latestScan = overview.get("latest_scan");
        if (latestScan != null && !latestScan.isNull()) {
            LocalDateTime completed = parseTime(JsonUtils.getText(latestScan, "completed_at"));
            if (completed != null) {
                local.setLastScanAt(completed);
            }
            JsonNode recent = overview.get("recent_scans");
            if (recent != null && recent.isArray()) {
                local.setScanCount(recent.size());
            }
        }
        projectMapper.updateById(local);
    }

    private void applyProjectNode(AimonitorProjectDO local, JsonNode projectNode) {
        if (projectNode == null || projectNode.isNull()) {
            return;
        }
        String name = JsonUtils.getText(projectNode, "name");
        if (StrUtil.isNotBlank(name)) {
            local.setName(name);
        }
        String brand = JsonUtils.getText(projectNode, "brand_name");
        if (StrUtil.isNotBlank(brand)) {
            local.setBrandName(brand);
        }
        String website = JsonUtils.getText(projectNode, "website");
        if (website != null) {
            local.setWebsite(website);
        }
        String country = JsonUtils.getText(projectNode, "country");
        if (StrUtil.isNotBlank(country)) {
            local.setCountry(country);
        }
        String status = JsonUtils.getText(projectNode, "status");
        if (StrUtil.isNotBlank(status)) {
            local.setStatus(status);
        }
        String category = JsonUtils.getText(projectNode, "category");
        if (category != null) {
            local.setCategory(category);
        }
        String businessType = JsonUtils.getText(projectNode, "business_type");
        if (businessType != null) {
            local.setBusinessType(businessType);
        }
        String platforms = joinPlatforms(projectNode.get("platforms"), null);
        if (platforms != null) {
            local.setPlatforms(platforms);
        }
    }

    private static void putIfNotBlank(Map<String, Object> body, String key, String value) {
        if (StrUtil.isNotBlank(value)) {
            body.put(key, value);
        }
    }

    private static String joinPlatforms(JsonNode node, List<String> fallback) {
        if (node != null && node.isArray()) {
            StringBuilder sb = new StringBuilder();
            node.forEach(item -> {
                String text = item == null || item.isNull() ? null : item.asText();
                if (StrUtil.isBlank(text)) {
                    return;
                }
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(text);
            });
            return sb.toString();
        }
        if (CollUtil.isNotEmpty(fallback)) {
            return String.join(",", fallback);
        }
        return null;
    }

    private static LocalDateTime parseTime(String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw).toLocalDateTime();
        } catch (Exception ignored) {
            try {
                return LocalDateTime.parse(raw);
            } catch (Exception ignored2) {
                return null;
            }
        }
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

}
