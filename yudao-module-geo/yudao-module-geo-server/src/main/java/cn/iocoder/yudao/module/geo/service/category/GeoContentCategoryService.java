package cn.iocoder.yudao.module.geo.service.category;

import cn.iocoder.yudao.module.geo.controller.admin.category.vo.GeoContentCategorySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.category.GeoContentCategoryDO;
import jakarta.validation.Valid;

import java.util.List;

public interface GeoContentCategoryService {

    Long create(@Valid GeoContentCategorySaveReqVO createReqVO);

    void update(@Valid GeoContentCategorySaveReqVO updateReqVO);

    void delete(Long id);

    GeoContentCategoryDO get(Long id);

    List<GeoContentCategoryDO> getList();

}
