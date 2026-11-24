package cn.iocoder.yudao.module.geo.service.site;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSitePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSiteSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.site.GeoSiteDO;
import cn.iocoder.yudao.module.geo.dal.mysql.site.GeoSiteMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.SITE_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.SITE_NOT_EXISTS;

@Service
@Validated
public class GeoSiteServiceImpl implements GeoSiteService {

    @Resource
    private GeoSiteMapper siteMapper;

    @Override
    public Long createSite(GeoSiteSaveReqVO createReqVO) {
        validateNameUnique(null, createReqVO.getName());
        GeoSiteDO site = BeanUtils.toBean(createReqVO, GeoSiteDO.class);
        if (StrUtil.isBlank(site.getStatus())) {
            site.setStatus("draft");
        }
        if (StrUtil.isBlank(site.getDeliveryRegion())) {
            site.setDeliveryRegion("global");
        }
        siteMapper.insert(site);
        return site.getId();
    }

    @Override
    public void updateSite(GeoSiteSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        validateNameUnique(updateReqVO.getId(), updateReqVO.getName());
        GeoSiteDO updateObj = BeanUtils.toBean(updateReqVO, GeoSiteDO.class);
        siteMapper.updateById(updateObj);
    }

    @Override
    public void deleteSite(Long id) {
        validateExists(id);
        siteMapper.deleteById(id);
    }

    @Override
    public GeoSiteDO getSite(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoSiteDO> getSitePage(GeoSitePageReqVO pageReqVO) {
        return siteMapper.selectPage(pageReqVO);
    }

    private GeoSiteDO validateExists(Long id) {
        if (id == null) {
            throw exception(SITE_NOT_EXISTS);
        }
        GeoSiteDO site = siteMapper.selectById(id);
        if (site == null) {
            throw exception(SITE_NOT_EXISTS);
        }
        return site;
    }

    private void validateNameUnique(Long id, String name) {
        GeoSiteDO existing = siteMapper.selectByName(name);
        if (existing == null) {
            return;
        }
        if (id == null || !existing.getId().equals(id)) {
            throw exception(SITE_NAME_DUPLICATE);
        }
    }

}
