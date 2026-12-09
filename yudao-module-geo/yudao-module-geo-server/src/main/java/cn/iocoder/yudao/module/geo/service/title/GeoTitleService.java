package cn.iocoder.yudao.module.geo.service.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;

public interface GeoTitleService {

    Long create(GeoTitleSaveReqVO createReqVO);

    void update(GeoTitleSaveReqVO updateReqVO);

    void delete(Long id);

    void deleteList(java.util.List<Long> ids);

    GeoTitleDO get(Long id);

    PageResult<GeoTitleDO> getPage(GeoTitlePageReqVO pageReqVO);

    /** 按行导入标题，返回成功条数 */
    int importLines(GeoTitleImportReqVO importReqVO);

}
