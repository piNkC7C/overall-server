package cn.iocoder.yudao.module.geo.service.author;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;

public interface GeoAuthorService {

    Long create(GeoAuthorSaveReqVO createReqVO);

    void update(GeoAuthorSaveReqVO updateReqVO);

    void delete(Long id);

    GeoAuthorDO get(Long id);

    PageResult<GeoAuthorDO> getPage(GeoAuthorPageReqVO pageReqVO);

    GeoAuthorSummaryRespVO getSummary();

}
