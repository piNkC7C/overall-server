package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;

import java.util.List;

public interface GeoKeywordService {

    Long create(GeoKeywordSaveReqVO createReqVO);

    void update(GeoKeywordSaveReqVO updateReqVO);

    void delete(Long id);

    GeoKeywordDO get(Long id);

    PageResult<GeoKeywordDO> getPage(GeoKeywordPageReqVO pageReqVO);

}
