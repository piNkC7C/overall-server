package cn.iocoder.yudao.module.geo.dal.mysql.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoTitleLibraryMapper extends BaseMapperX<GeoTitleLibraryDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoTitleLibraryDO> selectPage(GeoTitleLibraryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoTitleLibraryDO>()
                .likeIfPresent(GeoTitleLibraryDO::getName, reqVO.getName())
                .orderByDesc(GeoTitleLibraryDO::getId));
    }

}
