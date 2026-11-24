package cn.iocoder.yudao.module.geo.dal.mysql.site;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.site.vo.GeoSitePageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.site.GeoSiteDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoSiteMapper extends BaseMapperX<GeoSiteDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoSiteDO> selectPage(GeoSitePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoSiteDO>()
                .likeIfPresent(GeoSiteDO::getName, reqVO.getName())
                .eqIfPresent(GeoSiteDO::getStatus, reqVO.getStatus())
                .eqIfPresent(GeoSiteDO::getDeliveryRegion, reqVO.getDeliveryRegion())
                .orderByDesc(GeoSiteDO::getId));
    }

    default GeoSiteDO selectByName(String name) {
        return selectOne(GeoSiteDO::getName, name);
    }

}
