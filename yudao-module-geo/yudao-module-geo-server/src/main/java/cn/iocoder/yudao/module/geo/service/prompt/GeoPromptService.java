package cn.iocoder.yudao.module.geo.service.prompt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.prompt.GeoPromptDO;

import java.util.List;

public interface GeoPromptService {

    Long create(GeoPromptSaveReqVO createReqVO);

    void update(GeoPromptSaveReqVO updateReqVO);

    void delete(Long id);

    GeoPromptDO get(Long id);

    PageResult<GeoPromptDO> getPage(GeoPromptPageReqVO pageReqVO);

}
