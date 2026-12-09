package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;

import java.util.List;

public interface GeoKeywordLibraryService {

    Long create(GeoKeywordLibrarySaveReqVO createReqVO);

    void update(GeoKeywordLibrarySaveReqVO updateReqVO);

    void delete(Long id);

    GeoKeywordLibraryDO get(Long id);

    GeoKeywordLibraryRespVO getResp(Long id);

    PageResult<GeoKeywordLibraryDO> getPage(GeoKeywordLibraryPageReqVO pageReqVO);

    PageResult<GeoKeywordLibraryRespVO> getRespPage(GeoKeywordLibraryPageReqVO pageReqVO);

    GeoKeywordLibrarySummaryRespVO getSummary(Long aimonitorProjectId, String name);

    List<GeoProjectOptionRespVO> getProjectOptions(String keyword);

}
