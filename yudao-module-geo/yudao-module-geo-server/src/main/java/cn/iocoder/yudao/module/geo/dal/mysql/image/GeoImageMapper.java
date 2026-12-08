package cn.iocoder.yudao.module.geo.dal.mysql.image;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImagePageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoImageMapper extends BaseMapperX<GeoImageDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoImageDO> selectPage(GeoImagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoImageDO>()
                .eqIfPresent(GeoImageDO::getLibraryId, reqVO.getLibraryId())
                .likeIfPresent(GeoImageDO::getName, reqVO.getName())
                .orderByDesc(GeoImageDO::getId));
    }

}
