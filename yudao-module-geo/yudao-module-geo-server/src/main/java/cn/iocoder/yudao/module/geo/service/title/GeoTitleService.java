package cn.iocoder.yudao.module.geo.service.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;

import java.util.List;

public interface GeoTitleService {

    Long create(GeoTitleSaveReqVO createReqVO);

    void update(GeoTitleSaveReqVO updateReqVO);

    void delete(Long id);

    GeoTitleDO get(Long id);

    PageResult<GeoTitleDO> getPage(GeoTitlePageReqVO pageReqVO);

}
