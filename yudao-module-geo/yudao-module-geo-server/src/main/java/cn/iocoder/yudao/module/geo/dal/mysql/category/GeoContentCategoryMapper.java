package cn.iocoder.yudao.module.geo.dal.mysql.category;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.category.GeoContentCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoContentCategoryMapper extends BaseMapperX<GeoContentCategoryDO> {

    default List<GeoContentCategoryDO> selectListOrdered() {
        return selectList(new LambdaQueryWrapperX<GeoContentCategoryDO>()
                .orderByAsc(GeoContentCategoryDO::getSortOrder)
                .orderByAsc(GeoContentCategoryDO::getId));
    }

    default GeoContentCategoryDO selectByName(String name) {
        return selectOne(new LambdaQueryWrapperX<GeoContentCategoryDO>()
                .eq(GeoContentCategoryDO::getName, name)
                .last("LIMIT 1"));
    }

}
