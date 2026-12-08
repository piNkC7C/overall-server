package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;

import java.util.List;

public interface GeoKeywordLibraryService {

    Long create(GeoKeywordLibrarySaveReqVO createReqVO);

    void update(GeoKeywordLibrarySaveReqVO updateReqVO);

    void delete(Long id);

    GeoKeywordLibraryDO get(Long id);

    PageResult<GeoKeywordLibraryDO> getPage(GeoKeywordLibraryPageReqVO pageReqVO);

}
