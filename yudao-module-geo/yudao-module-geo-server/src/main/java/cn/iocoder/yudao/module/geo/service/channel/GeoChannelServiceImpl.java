package cn.iocoder.yudao.module.geo.service.channel;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.channel.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoChannelDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoPublishPlatformDO;
import cn.iocoder.yudao.module.geo.dal.mysql.channel.GeoChannelMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.channel.GeoPublishPlatformMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

@Service
@Validated
public class GeoChannelServiceImpl implements GeoChannelService {

    private static final String METHOD_WORDPRESS = "wordpress";
    private static final String METHOD_THIRD_PARTY_API = "third_party_api";
    /** 自定义社媒平台：仅打开外链，不可配置账号 */
    private static final String METHOD_SOCIAL = "social";
    private static final Set<String> METHODS = Set.of(METHOD_WORDPRESS, METHOD_THIRD_PARTY_API, METHOD_SOCIAL);
    private static final Set<String> WP_POST_STATUSES = Set.of("publish", "draft", "pending", "private");
    private static final Set<String> WP_IMAGE_STRATEGIES = Set.of("upload_to_media", "keep_original");
    private static final Set<String> GENERIC_AUTH_TYPES = Set.of("none", "bearer", "basic", "header_key", "hmac");
    private static final Set<String> GENERIC_PAYLOAD_WRAPPERS = Set.of("none", "data");

    @Resource
    private GeoChannelMapper channelMapper;
    @Resource
    private GeoPublishPlatformMapper platformMapper;

    @Override
    public Long createChannel(GeoChannelSaveReqVO createReqVO) {
        String method = normalizeMethod(createReqVO.getPublishMethod());
        validateNameUnique(null, createReqVO.getName());
        Map<String, Object> config = normalizeConfig(method, createReqVO.getConfig());
        validateSecretOnCreate(method, config, createReqVO.getSecret());
        String endpointUrl = resolveEndpointUrl(method, createReqVO.getEndpointUrl(), config);
        String domain = resolveDomain(method, createReqVO.getDomain(), endpointUrl);

        GeoChannelDO channel = new GeoChannelDO();
        channel.setName(StrUtil.trim(createReqVO.getName()));
        channel.setPublishMethod(method);
        channel.setDomain(domain);
        channel.setEndpointUrl(endpointUrl);
        // 发布源无启停产品概念；库字段固定 active
        channel.setStatus("active");
        channel.setDescription(StrUtil.trim(createReqVO.getDescription()));
        channel.setConfigJson(JsonUtils.toJsonString(config));
        if (!METHOD_SOCIAL.equals(method)) {
            channel.setSecret(StrUtil.trim(createReqVO.getSecret()));
        }
        channelMapper.insert(channel);
        return channel.getId();
    }

    @Override
    public void updateChannel(GeoChannelSaveReqVO updateReqVO) {
        GeoChannelDO existing = validateExists(updateReqVO.getId());
        String method = existing.getPublishMethod();
        if (!Objects.equals(method, normalizeMethod(updateReqVO.getPublishMethod()))) {
            throw exception(CHANNEL_METHOD_LOCKED);
        }
        validateNameUnique(updateReqVO.getId(), updateReqVO.getName());
        Map<String, Object> config = normalizeConfig(method, updateReqVO.getConfig());
        if (requiresSecret(method, config) && StrUtil.isBlank(existing.getSecret())
                && StrUtil.isBlank(updateReqVO.getSecret())) {
            throw exception(CHANNEL_SECRET_REQUIRED);
        }
        String endpointUrl = resolveEndpointUrl(method, updateReqVO.getEndpointUrl(), config);
        String domain = resolveDomain(method, updateReqVO.getDomain(), endpointUrl);

        GeoChannelDO updateObj = new GeoChannelDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setName(StrUtil.trim(updateReqVO.getName()));
        updateObj.setPublishMethod(method);
        updateObj.setDomain(domain);
        updateObj.setEndpointUrl(endpointUrl);
        updateObj.setStatus("active");
        updateObj.setDescription(StrUtil.trim(updateReqVO.getDescription()));
        updateObj.setConfigJson(JsonUtils.toJsonString(config));
        if (!METHOD_SOCIAL.equals(method) && StrUtil.isNotBlank(updateReqVO.getSecret())) {
            updateObj.setSecret(StrUtil.trim(updateReqVO.getSecret()));
        }
        channelMapper.updateById(updateObj);
    }

    @Override
    public void updateStatus(GeoChannelStatusReqVO reqVO) {
        // 产品无启停；保留接口兼容，强制写 active
        validateExists(reqVO.getId());
        GeoChannelDO updateObj = new GeoChannelDO();
        updateObj.setId(reqVO.getId());
        updateObj.setStatus("active");
        channelMapper.updateById(updateObj);
    }

    @Override
    public void deleteChannel(Long id) {
        validateExists(id);
        channelMapper.deleteById(id);
    }

    @Override
    public void deleteChannelList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        ids.forEach(this::deleteChannel);
    }

    @Override
    public GeoChannelDO getChannel(Long id) {
        return validateExists(id);
    }

    @Override
    public GeoChannelRespVO getChannelResp(Long id) {
        return toResp(validateExists(id));
    }

    @Override
    public PageResult<GeoChannelRespVO> getChannelPage(GeoChannelPageReqVO pageReqVO) {
        PageResult<GeoChannelDO> page = channelMapper.selectPage(pageReqVO);
        return new PageResult<>(page.getList().stream().map(this::toResp).collect(Collectors.toList()), page.getTotal());
    }

    @Override
    public PageResult<GeoChannelUnifiedRespVO> getUnifiedPage(GeoChannelUnifiedPageReqVO pageReqVO) {
        String sourceKind = StrUtil.trim(pageReqVO.getSourceKind());
        String publishMethod = StrUtil.trim(pageReqVO.getPublishMethod());
        String name = StrUtil.trim(pageReqVO.getName());

        List<GeoChannelUnifiedRespVO> rows = new ArrayList<>();

        boolean includePlatform = StrUtil.isBlank(sourceKind) || "builtin".equals(sourceKind);
        boolean includeCustom = StrUtil.isBlank(sourceKind) || "custom".equals(sourceKind);
        // 内置平台均为社媒；筛 WordPress / 三方 API 时不出现
        boolean platformMethodOk = StrUtil.isBlank(publishMethod) || METHOD_SOCIAL.equals(publishMethod);

        if (includePlatform && platformMethodOk) {
            GeoPublishPlatformListReqVO platformReq = new GeoPublishPlatformListReqVO();
            platformReq.setName(StrUtil.blankToDefault(name, null));
            for (GeoPublishPlatformDO platform : platformMapper.selectList(platformReq)) {
                rows.add(toUnifiedPlatform(platform));
            }
        }

        if (includeCustom) {
            String methodFilter = StrUtil.blankToDefault(publishMethod, null);
            for (GeoChannelDO channel : channelMapper.selectListByFilter(
                    StrUtil.blankToDefault(name, null), methodFilter)) {
                rows.add(toUnifiedCustom(channel));
            }
        }

        long total = rows.size();
        int pageNo = pageReqVO.getPageNo() == null ? 1 : pageReqVO.getPageNo();
        int pageSize = pageReqVO.getPageSize() == null ? 10 : pageReqVO.getPageSize();
        int from = Math.max(0, (pageNo - 1) * pageSize);
        if (from >= rows.size()) {
            return new PageResult<>(Collections.emptyList(), total);
        }
        int to = Math.min(rows.size(), from + pageSize);
        return new PageResult<>(rows.subList(from, to), total);
    }

    @Override
    public List<GeoPublishPlatformDO> getPlatformList(GeoPublishPlatformListReqVO reqVO) {
        return platformMapper.selectList(reqVO);
    }

    private GeoChannelUnifiedRespVO toUnifiedPlatform(GeoPublishPlatformDO platform) {
        GeoChannelUnifiedRespVO vo = new GeoChannelUnifiedRespVO();
        vo.setRowKind("platform");
        vo.setId(platform.getId());
        vo.setCode(platform.getCode());
        // name / nameEn / nameZh：内置三字段；前端按界面语言切换展示
        vo.setName(platform.getName());
        vo.setNameEn(platform.getName());
        vo.setNameZh(platform.getNameZh());
        vo.setSourceKind("builtin");
        vo.setPublishMethod(METHOD_SOCIAL);
        vo.setLogoUrl(platform.getLogoUrl());
        vo.setPlatformUrl(platform.getPlatformUrl());
        vo.setDomain(normalizeDomain(platform.getPlatformUrl()));
        vo.setEndpointUrl(platform.getPlatformUrl());
        vo.setAccountConfigurable(Boolean.TRUE.equals(platform.getAccountConfigurable()));
        vo.setCreateTime(platform.getCreateTime());
        return vo;
    }

    private GeoChannelUnifiedRespVO toUnifiedCustom(GeoChannelDO channel) {
        Map<String, Object> config = parseConfig(channel.getConfigJson());
        GeoChannelUnifiedRespVO vo = new GeoChannelUnifiedRespVO();
        vo.setRowKind("custom");
        vo.setId(channel.getId());
        // 自定义仅单名称字段
        vo.setName(channel.getName());
        vo.setNameEn(null);
        vo.setNameZh(null);
        vo.setSourceKind("custom");
        vo.setPublishMethod(channel.getPublishMethod());
        vo.setLogoUrl(trim(config.get("logo_url")));
        String platformUrl = trim(config.get("platform_url"));
        if (StrUtil.isBlank(platformUrl)) {
            platformUrl = StrUtil.blankToDefault(channel.getEndpointUrl(), "");
        }
        vo.setPlatformUrl(platformUrl);
        vo.setDomain(channel.getDomain());
        vo.setEndpointUrl(channel.getEndpointUrl());
        vo.setAccountConfigurable(false);
        vo.setCreateTime(channel.getCreateTime());
        return vo;
    }

    @Override
    public GeoChannelSummaryRespVO getSummary() {
        long platformCount = platformMapper.selectCount();
        long socialCustom = channelMapper.selectCountByMethod(METHOD_SOCIAL);
        long wordpressCount = channelMapper.selectCountByMethod(METHOD_WORDPRESS);
        long thirdPartyApiCount = channelMapper.selectCountByMethod(METHOD_THIRD_PARTY_API);
        GeoChannelSummaryRespVO vo = new GeoChannelSummaryRespVO();
        vo.setTotalCount(platformCount + socialCustom + wordpressCount + thirdPartyApiCount);
        vo.setSocialCount(platformCount + socialCustom);
        vo.setWordpressCount(wordpressCount);
        vo.setThirdPartyApiCount(thirdPartyApiCount);
        return vo;
    }

    private GeoChannelRespVO toResp(GeoChannelDO channel) {
        GeoChannelRespVO vo = BeanUtils.toBean(channel, GeoChannelRespVO.class);
        vo.setConfig(parseConfig(channel.getConfigJson()));
        vo.setSecretConfigured(StrUtil.isNotBlank(channel.getSecret()));
        return vo;
    }

    private Map<String, Object> parseConfig(String json) {
        if (StrUtil.isBlank(json)) {
            return new LinkedHashMap<>();
        }
        Map<String, Object> map = JsonUtils.parseObject(json, Map.class);
        return map != null ? map : new LinkedHashMap<>();
    }

    private String normalizeMethod(String method) {
        String value = StrUtil.trim(method);
        if (!METHODS.contains(value)) {
            throw exception(CHANNEL_METHOD_LOCKED);
        }
        return value;
    }

    private String normalizeDomain(String domain) {
        String value = StrUtil.trim(domain);
        value = StrUtil.removePrefixIgnoreCase(value, "https://");
        value = StrUtil.removePrefixIgnoreCase(value, "http://");
        int slash = value.indexOf('/');
        if (slash >= 0) {
            value = value.substring(0, slash);
        }
        return value;
    }

    private void validateSecretOnCreate(String method, Map<String, Object> config, String secret) {
        if (requiresSecret(method, config) && StrUtil.isBlank(secret)) {
            throw exception(CHANNEL_SECRET_REQUIRED);
        }
    }

    private boolean requiresSecret(String method, Map<String, Object> config) {
        if (METHOD_WORDPRESS.equals(method)) {
            return true;
        }
        if (METHOD_THIRD_PARTY_API.equals(method)) {
            String auth = String.valueOf(config.getOrDefault("generic_auth_type", "bearer"));
            return !"none".equals(auth);
        }
        return false;
    }

    private String resolveEndpointUrl(String method, String endpointUrl, Map<String, Object> config) {
        if (METHOD_SOCIAL.equals(method)) {
            String platformUrl = trim(config.get("platform_url"));
            if (StrUtil.isBlank(platformUrl)) {
                throw exception(CHANNEL_PLATFORM_URL_REQUIRED);
            }
            return platformUrl;
        }
        String value = StrUtil.trim(endpointUrl);
        if (StrUtil.isBlank(value)) {
            throw exception(CHANNEL_PLATFORM_URL_REQUIRED);
        }
        return value;
    }

    private String resolveDomain(String method, String domain, String endpointUrl) {
        if (StrUtil.isNotBlank(domain)) {
            return normalizeDomain(domain);
        }
        return normalizeDomain(endpointUrl);
    }

    private Map<String, Object> normalizeConfig(String method, Map<String, Object> raw) {
        Map<String, Object> stored = raw != null ? raw : Collections.emptyMap();
        if (METHOD_WORDPRESS.equals(method)) {
            return normalizeWordpressConfig(stored);
        }
        if (METHOD_SOCIAL.equals(method)) {
            return normalizeSocialConfig(stored);
        }
        return normalizeGenericConfig(stored);
    }

    private Map<String, Object> normalizeSocialConfig(Map<String, Object> stored) {
        Map<String, Object> config = new LinkedHashMap<>();
        String platformUrl = trim(stored.get("platform_url"));
        if (StrUtil.isBlank(platformUrl)) {
            throw exception(CHANNEL_PLATFORM_URL_REQUIRED);
        }
        config.put("platform_url", platformUrl);
        config.put("logo_url", trim(stored.get("logo_url")));
        // 自定义社媒一律不可配置账号（仅新开标签页打开平台）
        config.put("account_configurable", false);
        return config;
    }

    private Map<String, Object> normalizeWordpressConfig(Map<String, Object> stored) {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("wordpress_username", trim(stored.get("wordpress_username")));
        String postStatus = trim(stored.get("wordpress_post_status"));
        config.put("wordpress_post_status", WP_POST_STATUSES.contains(postStatus) ? postStatus : "draft");
        String imageStrategy = trim(stored.get("wordpress_image_strategy"));
        config.put("wordpress_image_strategy",
                WP_IMAGE_STRATEGIES.contains(imageStrategy) ? imageStrategy : "upload_to_media");
        config.put("wordpress_post_type", defaultText(stored.get("wordpress_post_type"), "post"));
        config.put("wordpress_post_type_rest_base", defaultText(stored.get("wordpress_post_type_rest_base"), "posts"));
        config.put("wordpress_post_type_rest_namespace",
                defaultText(stored.get("wordpress_post_type_rest_namespace"), "wp/v2"));
        config.put("wordpress_category_strategy", defaultText(stored.get("wordpress_category_strategy"), "fixed"));
        config.put("wordpress_fixed_category", trim(stored.get("wordpress_fixed_category")));
        config.put("wordpress_fixed_taxonomy", trim(stored.get("wordpress_fixed_taxonomy")));
        config.put("wordpress_fixed_taxonomy_rest_base", trim(stored.get("wordpress_fixed_taxonomy_rest_base")));
        config.put("wordpress_fixed_taxonomy_rest_namespace",
                defaultText(stored.get("wordpress_fixed_taxonomy_rest_namespace"), "wp/v2"));
        config.put("wordpress_fixed_term_id", stored.get("wordpress_fixed_term_id"));
        config.put("wordpress_fixed_term_name", trim(stored.get("wordpress_fixed_term_name")));
        config.put("wordpress_tag_strategy", defaultText(stored.get("wordpress_tag_strategy"), "disabled"));
        config.put("wordpress_selected_tag_taxonomy", trim(stored.get("wordpress_selected_tag_taxonomy")));
        config.put("wordpress_selected_tag_rest_base", trim(stored.get("wordpress_selected_tag_rest_base")));
        config.put("wordpress_selected_tag_rest_namespace",
                defaultText(stored.get("wordpress_selected_tag_rest_namespace"), "wp/v2"));
        config.put("wordpress_selected_tag_ids", stored.getOrDefault("wordpress_selected_tag_ids", List.of()));
        config.put("wordpress_content_format", "html");
        if (StrUtil.isBlank(String.valueOf(config.get("wordpress_username")))) {
            throw exception(CHANNEL_SECRET_REQUIRED);
        }
        return config;
    }

    private Map<String, Object> normalizeGenericConfig(Map<String, Object> stored) {
        Map<String, Object> config = new LinkedHashMap<>();
        String authType = trim(stored.get("generic_auth_type"));
        config.put("generic_auth_type", GENERIC_AUTH_TYPES.contains(authType) ? authType : "bearer");
        config.put("generic_basic_username", trim(stored.get("generic_basic_username")));
        config.put("generic_header_name", defaultText(stored.get("generic_header_name"), "X-API-Key"));
        config.put("generic_hmac_key_id_header",
                defaultText(stored.get("generic_hmac_key_id_header"), "X-Fangzhou-Key-Id"));
        config.put("generic_hmac_signature_header",
                defaultText(stored.get("generic_hmac_signature_header"), "X-Fangzhou-Signature"));
        config.put("generic_hmac_timestamp_header",
                defaultText(stored.get("generic_hmac_timestamp_header"), "X-Fangzhou-Timestamp"));
        config.put("generic_hmac_nonce_header",
                defaultText(stored.get("generic_hmac_nonce_header"), "X-Fangzhou-Nonce"));
        config.put("generic_hmac_body_hash_header",
                defaultText(stored.get("generic_hmac_body_hash_header"), "X-Fangzhou-Body-Hash"));
        int timeout = parseInt(stored.get("generic_timeout_seconds"), 30);
        config.put("generic_timeout_seconds", Math.min(120, Math.max(5, timeout)));
        config.put("generic_success_statuses",
                defaultText(stored.get("generic_success_statuses"), "200,201,202,204"));
        config.put("generic_health_method", defaultText(stored.get("generic_health_method"), "GET"));
        config.put("generic_health_path", defaultText(stored.get("generic_health_path"), "/health"));
        config.put("generic_publish_method", defaultText(stored.get("generic_publish_method"), "POST"));
        config.put("generic_publish_path", defaultText(stored.get("generic_publish_path"), "/articles"));
        config.put("generic_update_method", defaultText(stored.get("generic_update_method"), "POST"));
        config.put("generic_update_path", defaultText(stored.get("generic_update_path"), "/articles/{remote_id}"));
        config.put("generic_delete_method", defaultText(stored.get("generic_delete_method"), "DELETE"));
        config.put("generic_delete_path", defaultText(stored.get("generic_delete_path"), "/articles/{remote_id}"));
        config.put("generic_settings_method", defaultText(stored.get("generic_settings_method"), "POST"));
        config.put("generic_settings_path", trim(stored.get("generic_settings_path")));
        String wrapper = trim(stored.get("generic_payload_wrapper"));
        config.put("generic_payload_wrapper", GENERIC_PAYLOAD_WRAPPERS.contains(wrapper) ? wrapper : "none");
        config.put("generic_remote_id_path", defaultText(stored.get("generic_remote_id_path"), "id"));
        config.put("generic_remote_url_path", defaultText(stored.get("generic_remote_url_path"), "url"));
        if ("basic".equals(config.get("generic_auth_type"))
                && StrUtil.isBlank(String.valueOf(config.get("generic_basic_username")))) {
            throw exception(CHANNEL_SECRET_REQUIRED);
        }
        return config;
    }

    private static String trim(Object value) {
        return value == null ? "" : StrUtil.trim(String.valueOf(value));
    }

    private static String defaultText(Object value, String fallback) {
        String text = trim(value);
        return StrUtil.isBlank(text) ? fallback : text;
    }

    private static int parseInt(Object value, int fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private GeoChannelDO validateExists(Long id) {
        if (id == null) {
            throw exception(CHANNEL_NOT_EXISTS);
        }
        GeoChannelDO channel = channelMapper.selectById(id);
        if (channel == null) {
            throw exception(CHANNEL_NOT_EXISTS);
        }
        return channel;
    }

    private void validateNameUnique(Long id, String name) {
        GeoChannelDO existing = channelMapper.selectByName(StrUtil.trim(name));
        if (existing == null) {
            return;
        }
        if (id == null || !existing.getId().equals(id)) {
            throw exception(CHANNEL_NAME_DUPLICATE);
        }
    }

}
