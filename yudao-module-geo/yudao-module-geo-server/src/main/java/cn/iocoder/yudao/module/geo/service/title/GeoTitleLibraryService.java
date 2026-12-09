package cn.iocoder.yudao.module.geo.service.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;

import java.util.List;

public interface GeoTitleLibraryService {

    Long create(GeoTitleLibrarySaveReqVO createReqVO);

    void update(GeoTitleLibrarySaveReqVO updateReqVO);

    void delete(Long id);

    GeoTitleLibraryDO get(Long id);

    GeoTitleLibraryRespVO getResp(Long id);

    PageResult<GeoTitleLibraryDO> getPage(GeoTitleLibraryPageReqVO pageReqVO);

    PageResult<GeoTitleLibraryRespVO> getRespPage(GeoTitleLibraryPageReqVO pageReqVO);

    GeoTitleLibrarySummaryRespVO getSummary(Long aimonitorProjectId, String name);

    List<GeoProjectOptionRespVO> getProjectOptions(String keyword);

}
