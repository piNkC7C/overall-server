package cn.iocoder.yudao.module.geo.dal.mysql.channel;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.channel.vo.GeoPublishPlatformListReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoPublishPlatformDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoPublishPlatformMapper extends BaseMapperX<GeoPublishPlatformDO> {

    default List<GeoPublishPlatformDO> selectList(GeoPublishPlatformListReqVO reqVO) {
        LambdaQueryWrapperX<GeoPublishPlatformDO> wrapper = new LambdaQueryWrapperX<>();
        wrapper.eqIfPresent(GeoPublishPlatformDO::getAccountConfigurable, reqVO.getAccountConfigurable())
                .eqIfPresent(GeoPublishPlatformDO::getStatus, reqVO.getStatus());
        if (reqVO.getName() != null && !reqVO.getName().isBlank()) {
            String keyword = reqVO.getName().trim();
            wrapper.and(w -> w.like(GeoPublishPlatformDO::getName, keyword)
                    .or()
                    .like(GeoPublishPlatformDO::getNameZh, keyword));
        }
        wrapper.orderByAsc(GeoPublishPlatformDO::getSort)
                .orderByAsc(GeoPublishPlatformDO::getId);
        return selectList(wrapper);
    }

    default long selectConfigurableCount() {
        return selectCount(GeoPublishPlatformDO::getAccountConfigurable, true);
    }

}
