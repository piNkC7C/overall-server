package cn.iocoder.yudao.module.geo.service.image;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImagePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;

public interface GeoImageService {

    Long create(GeoImageSaveReqVO createReqVO);

    void update(GeoImageSaveReqVO updateReqVO);

    void delete(Long id);

    GeoImageDO get(Long id);

    PageResult<GeoImageDO> getPage(GeoImagePageReqVO pageReqVO);

    /** 按行导入图片，返回成功条数 */
    int importLines(GeoImageImportReqVO importReqVO);

}
