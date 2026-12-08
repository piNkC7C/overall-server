package cn.iocoder.yudao.module.geo.service.aimodel;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;

import java.util.List;

public interface GeoAiModelService {

    Long create(GeoAiModelSaveReqVO createReqVO);

    void update(GeoAiModelSaveReqVO updateReqVO);

    void delete(Long id);

    GeoAiModelDO get(Long id);

    PageResult<GeoAiModelDO> getPage(GeoAiModelPageReqVO pageReqVO);

    List<GeoAiModelDO> getSimpleList(String modelType);

}
