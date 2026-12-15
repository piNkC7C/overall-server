package cn.iocoder.yudao.module.geo.service.publish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.*;

public interface GeoPublishJobService {

    Long createManual(GeoPublishJobCreateReqVO reqVO);

    Long retry(Long jobId);

    GeoPublishJobRespVO get(Long id);

    GeoPublishJobRespVO getStatus(Long id);

    PageResult<GeoPublishJobRespVO> getPage(GeoPublishJobPageReqVO reqVO);

    GeoPublishJobSummaryRespVO getSummary();

    void delete(Long id);
}
