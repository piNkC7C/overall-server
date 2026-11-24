package cn.iocoder.yudao.module.geo.service.site;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSitePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSiteSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.site.GeoSiteDO;
import jakarta.validation.Valid;

public interface GeoSiteService {

    Long createSite(@Valid GeoSiteSaveReqVO createReqVO);

    void updateSite(@Valid GeoSiteSaveReqVO updateReqVO);

    void deleteSite(Long id);

    GeoSiteDO getSite(Long id);

    PageResult<GeoSiteDO> getSitePage(GeoSitePageReqVO pageReqVO);

}
