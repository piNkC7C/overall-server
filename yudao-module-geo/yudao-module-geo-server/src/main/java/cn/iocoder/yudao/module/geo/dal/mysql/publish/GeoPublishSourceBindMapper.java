package cn.iocoder.yudao.module.geo.dal.mysql.publish;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoPublishSourceBindDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface GeoPublishSourceBindMapper extends BaseMapperX<GeoPublishSourceBindDO> {

    default List<GeoPublishSourceBindDO> selectByOwner(String ownerType, Long ownerId) {
        return selectList(new LambdaQueryWrapperX<GeoPublishSourceBindDO>()
                .eq(GeoPublishSourceBindDO::getOwnerType, ownerType)
                .eq(GeoPublishSourceBindDO::getOwnerId, ownerId)
                .orderByAsc(GeoPublishSourceBindDO::getSort)
                .orderByAsc(GeoPublishSourceBindDO::getId));
    }

    /** ownerId → bind count（同 ownerType 批量） */
    default Map<Long, Integer> selectCountMapByOwners(String ownerType, Collection<Long> ownerIds) {
        if (CollUtil.isEmpty(ownerIds)) {
            return Collections.emptyMap();
        }
        List<GeoPublishSourceBindDO> rows = selectList(new LambdaQueryWrapperX<GeoPublishSourceBindDO>()
                .eq(GeoPublishSourceBindDO::getOwnerType, ownerType)
                .in(GeoPublishSourceBindDO::getOwnerId, ownerIds));
        Map<Long, Integer> map = new HashMap<>();
        for (GeoPublishSourceBindDO row : rows) {
            if (row.getOwnerId() == null) {
                continue;
            }
            map.merge(row.getOwnerId(), 1, Integer::sum);
        }
        return map;
    }

    default void deleteByOwner(String ownerType, Long ownerId) {
        delete(new LambdaQueryWrapperX<GeoPublishSourceBindDO>()
                .eq(GeoPublishSourceBindDO::getOwnerType, ownerType)
                .eq(GeoPublishSourceBindDO::getOwnerId, ownerId));
    }

}
