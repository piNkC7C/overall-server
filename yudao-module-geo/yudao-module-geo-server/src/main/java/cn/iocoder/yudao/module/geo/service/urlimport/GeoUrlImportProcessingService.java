package cn.iocoder.yudao.module.geo.service.urlimport;

import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;

import java.util.Map;

/**
 * URL 智能采集编排（对齐 fzgeo UrlImportProcessingService 契约）。
 */
public interface GeoUrlImportProcessingService {

    boolean hasReadyAnalysisModel();

    void assertAnalysisModelReady();

    Map<String, String> normalizeInputUrl(String url);

    void process(GeoUrlImportJobDO job);

    int processQueuedJobs(int limit);

    Map<String, Object> commit(GeoUrlImportJobDO job);

}
