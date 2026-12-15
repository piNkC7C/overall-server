package cn.iocoder.yudao.module.geo.service.publish;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.GeoPublishTargetVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoChannelDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoPublishPlatformDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoPublishSourceBindDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoSocialAccountDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.site.GeoSiteDO;
import cn.iocoder.yudao.module.geo.dal.mysql.channel.GeoChannelMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.channel.GeoPublishPlatformMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.publish.GeoPublishSourceBindMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.publish.GeoSocialAccountMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.site.GeoSiteMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

@Service
@Validated
public class GeoPublishSourceBindServiceImpl implements GeoPublishSourceBindService {

    @Resource
    private GeoPublishSourceBindMapper bindMapper;
    @Resource
    private GeoSocialAccountMapper socialAccountMapper;
    @Resource
    private GeoChannelMapper channelMapper;
    @Resource
    private GeoSiteMapper siteMapper;
    @Resource
    private GeoPublishPlatformMapper platformMapper;

    @Override
    public List<GeoPublishTargetVO> listByOwner(String ownerType, Long ownerId) {
        List<GeoPublishSourceBindDO> rows = bindMapper.selectByOwner(ownerType, ownerId);
        List<GeoPublishTargetVO> list = new ArrayList<>(rows.size());
        for (GeoPublishSourceBindDO row : rows) {
            list.add(toTargetVO(row));
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replace(String ownerType, Long ownerId, List<GeoPublishTargetVO> sources) {
        if (!GeoPublishSourceBindDO.OWNER_TASK.equals(ownerType)
                && !GeoPublishSourceBindDO.OWNER_ARTICLE.equals(ownerType)) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
        List<GeoPublishTargetVO> safe = sources == null ? List.of() : sources;
        validateTargets(safe);
        bindMapper.deleteByOwner(ownerType, ownerId);
        int sort = 0;
        for (GeoPublishTargetVO src : safe) {
            GeoPublishSourceBindDO row = new GeoPublishSourceBindDO();
            row.setOwnerType(ownerType);
            row.setOwnerId(ownerId);
            row.setTargetType(src.getTargetType().trim());
            row.setPlatformCode(StrUtil.trim(src.getPlatformCode()));
            row.setSocialAccountId(src.getSocialAccountId());
            row.setChannelId(src.getChannelId());
            row.setSiteId(src.getSiteId());
            row.setSort(src.getSort() != null ? src.getSort() : sort++);
            bindMapper.insert(row);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyTaskBindsToArticleIfEmpty(Long taskId, Long articleId) {
        if (taskId == null || articleId == null) {
            return;
        }
        if (CollUtil.isNotEmpty(bindMapper.selectByOwner(GeoPublishSourceBindDO.OWNER_ARTICLE, articleId))) {
            return;
        }
        List<GeoPublishSourceBindDO> fromTask =
                bindMapper.selectByOwner(GeoPublishSourceBindDO.OWNER_TASK, taskId);
        if (CollUtil.isEmpty(fromTask)) {
            return;
        }
        for (GeoPublishSourceBindDO src : fromTask) {
            GeoPublishSourceBindDO row = new GeoPublishSourceBindDO();
            row.setOwnerType(GeoPublishSourceBindDO.OWNER_ARTICLE);
            row.setOwnerId(articleId);
            row.setTargetType(src.getTargetType());
            row.setPlatformCode(src.getPlatformCode());
            row.setSocialAccountId(src.getSocialAccountId());
            row.setChannelId(src.getChannelId());
            row.setSiteId(src.getSiteId());
            row.setSort(src.getSort());
            bindMapper.insert(row);
        }
    }

    @Override
    public void validateTargets(List<GeoPublishTargetVO> targets) {
        if (targets == null) {
            return;
        }
        for (GeoPublishTargetVO t : targets) {
            if (t == null || StrUtil.isBlank(t.getTargetType())) {
                throw exception(PUBLISH_JOB_TARGET_INVALID);
            }
            String type = t.getTargetType().trim();
            switch (type) {
                case GeoPublishSourceBindDO.TYPE_SOCIAL -> validateSocial(t);
                case GeoPublishSourceBindDO.TYPE_WORDPRESS, GeoPublishSourceBindDO.TYPE_THIRD_PARTY_API ->
                        validateChannel(t, type);
                case GeoPublishSourceBindDO.TYPE_SITE -> validateSite(t);
                default -> throw exception(PUBLISH_JOB_TARGET_INVALID);
            }
        }
    }

    @Override
    public String buildTargetLabel(GeoPublishTargetVO target) {
        if (target == null) {
            return "—";
        }
        if (StrUtil.isNotBlank(target.getLabel())) {
            return target.getLabel();
        }
        String type = StrUtil.trim(target.getTargetType());
        try {
            if (GeoPublishSourceBindDO.TYPE_SOCIAL.equals(type)) {
                GeoSocialAccountDO acc = socialAccountMapper.selectById(target.getSocialAccountId());
                if (acc != null && StrUtil.isNotBlank(acc.getName())) {
                    return acc.getName();
                }
                return StrUtil.blankToDefault(target.getPlatformCode(), "Social#" + target.getSocialAccountId());
            }
            if (GeoPublishSourceBindDO.TYPE_SITE.equals(type)) {
                GeoSiteDO site = siteMapper.selectById(target.getSiteId());
                return site != null && StrUtil.isNotBlank(site.getName())
                        ? site.getName()
                        : "Site#" + target.getSiteId();
            }
            GeoChannelDO ch = channelMapper.selectById(target.getChannelId());
            return ch != null && StrUtil.isNotBlank(ch.getName())
                    ? ch.getName()
                    : "Channel#" + target.getChannelId();
        } catch (Exception ignored) {
            return type;
        }
    }

    private void validateSocial(GeoPublishTargetVO t) {
        if (StrUtil.isBlank(t.getPlatformCode()) || t.getSocialAccountId() == null) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
        GeoPublishPlatformDO platform = platformMapper.selectOne(
                GeoPublishPlatformDO::getCode, t.getPlatformCode().trim());
        if (platform == null || !Boolean.TRUE.equals(platform.getAccountConfigurable())) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
        GeoSocialAccountDO account = socialAccountMapper.selectById(t.getSocialAccountId());
        if (account == null) {
            throw exception(SOCIAL_ACCOUNT_NOT_EXISTS);
        }
        if (!t.getPlatformCode().trim().equals(account.getPlatformCode())) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
    }

    private void validateChannel(GeoPublishTargetVO t, String method) {
        if (t.getChannelId() == null) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
        GeoChannelDO channel = channelMapper.selectById(t.getChannelId());
        if (channel == null || !method.equals(channel.getPublishMethod())) {
            throw exception(CHANNEL_NOT_EXISTS);
        }
    }

    private void validateSite(GeoPublishTargetVO t) {
        if (t.getSiteId() == null) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
        GeoSiteDO site = siteMapper.selectById(t.getSiteId());
        if (site == null) {
            throw exception(SITE_NOT_EXISTS);
        }
    }

    private GeoPublishTargetVO toTargetVO(GeoPublishSourceBindDO row) {
        GeoPublishTargetVO vo = new GeoPublishTargetVO();
        vo.setTargetType(row.getTargetType());
        vo.setPlatformCode(row.getPlatformCode());
        vo.setSocialAccountId(row.getSocialAccountId());
        vo.setChannelId(row.getChannelId());
        vo.setSiteId(row.getSiteId());
        vo.setSort(row.getSort());
        vo.setLabel(buildTargetLabel(vo));
        return vo;
    }

}
