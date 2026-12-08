package cn.iocoder.yudao.module.geo.dal.mysql.image;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoImageLibraryMapper extends BaseMapperX<GeoImageLibraryDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoImageLibraryDO> selectPage(GeoImageLibraryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoImageLibraryDO>()
                .likeIfPresent(GeoImageLibraryDO::getName, reqVO.getName())
                .orderByDesc(GeoImageLibraryDO::getId));
    }

}
