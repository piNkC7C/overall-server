package cn.iocoder.yudao.module.geo.dal.mysql.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoKeywordLibraryMapper extends BaseMapperX<GeoKeywordLibraryDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoKeywordLibraryDO> selectPage(GeoKeywordLibraryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoKeywordLibraryDO>()
                .likeIfPresent(GeoKeywordLibraryDO::getName, reqVO.getName())
                .orderByDesc(GeoKeywordLibraryDO::getId));
    }

}
