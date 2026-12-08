package cn.iocoder.yudao.module.geo.service.image;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;

import java.util.List;

public interface GeoImageLibraryService {

    Long create(GeoImageLibrarySaveReqVO createReqVO);

    void update(GeoImageLibrarySaveReqVO updateReqVO);

    void delete(Long id);

    GeoImageLibraryDO get(Long id);

    PageResult<GeoImageLibraryDO> getPage(GeoImageLibraryPageReqVO pageReqVO);

}
