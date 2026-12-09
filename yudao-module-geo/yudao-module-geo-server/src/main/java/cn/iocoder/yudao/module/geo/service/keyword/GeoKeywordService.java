package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;

import java.util.List;

public interface GeoKeywordService {

    Long create(GeoKeywordSaveReqVO createReqVO);

    void update(GeoKeywordSaveReqVO updateReqVO);

    void delete(Long id);

    void deleteList(List<Long> ids);

    GeoKeywordDO get(Long id);

    PageResult<GeoKeywordDO> getPage(GeoKeywordPageReqVO pageReqVO);

    /** 按行导入关键词，返回成功条数 */
    int importLines(GeoKeywordImportReqVO importReqVO);

}
