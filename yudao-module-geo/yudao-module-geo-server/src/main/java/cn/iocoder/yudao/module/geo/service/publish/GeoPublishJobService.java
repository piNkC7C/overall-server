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

    /** 文章最近一次发布任务摘要：jobId + status，无则 nulls */
    void fillArticleLastPublish(Long articleId, java.util.function.BiConsumer<Long, String> consumer);
}
