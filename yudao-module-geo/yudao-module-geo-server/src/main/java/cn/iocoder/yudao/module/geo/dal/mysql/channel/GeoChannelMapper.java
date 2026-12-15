package cn.iocoder.yudao.module.geo.dal.mysql.channel;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.channel.vo.GeoChannelPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoChannelDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoChannelMapper extends BaseMapperX<GeoChannelDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoChannelDO> selectPage(GeoChannelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoChannelDO>()
                .likeIfPresent(GeoChannelDO::getName, reqVO.getName())
                .eqIfPresent(GeoChannelDO::getPublishMethod, reqVO.getPublishMethod())
                .eqIfPresent(GeoChannelDO::getStatus, reqVO.getStatus())
                .orderByDesc(GeoChannelDO::getId));
    }

    default java.util.List<GeoChannelDO> selectListByFilter(String name, String publishMethod) {
        return selectList(new LambdaQueryWrapperX<GeoChannelDO>()
                .likeIfPresent(GeoChannelDO::getName, name)
                .eqIfPresent(GeoChannelDO::getPublishMethod, publishMethod)
                .orderByDesc(GeoChannelDO::getId));
    }

    default GeoChannelDO selectByName(String name) {
        return selectOne(GeoChannelDO::getName, name);
    }

    default long selectCountByMethod(String publishMethod) {
        return selectCount(GeoChannelDO::getPublishMethod, publishMethod);
    }

}
