package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportCommitReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportStatusRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportSummaryRespVO;

import java.util.Map;

public interface GeoUrlImportService {

    Long create(GeoUrlImportJobSaveReqVO createReqVO);

    PageResult<GeoUrlImportJobRespVO> getPage(GeoUrlImportJobPageReqVO pageReqVO);

    GeoUrlImportSummaryRespVO getSummary();

    GeoUrlImportJobRespVO get(Long id);

    void run(Long id);

    GeoUrlImportStatusRespVO status(Long id);

    Map<String, Object> commit(Long id, GeoUrlImportCommitReqVO reqVO);

    void retry(Long id);

    void delete(Long id);

}
