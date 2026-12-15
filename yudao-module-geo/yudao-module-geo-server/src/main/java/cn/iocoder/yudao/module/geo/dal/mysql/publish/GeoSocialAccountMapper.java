package cn.iocoder.yudao.module.geo.dal.mysql.publish;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoSocialAccountDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoSocialAccountMapper extends BaseMapperX<GeoSocialAccountDO> {

    default List<GeoSocialAccountDO> selectListByPlatform(String platformCode) {
        return selectList(new LambdaQueryWrapperX<GeoSocialAccountDO>()
                .eqIfPresent(GeoSocialAccountDO::getPlatformCode, platformCode)
                .eq(GeoSocialAccountDO::getStatus, "active")
                .orderByDesc(GeoSocialAccountDO::getId));
    }

}
