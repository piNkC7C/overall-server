package cn.iocoder.yudao.module.geo.dal.mysql.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoKeywordMapper extends BaseMapperX<GeoKeywordDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoKeywordDO> selectPage(GeoKeywordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoKeywordDO>()
                .eqIfPresent(GeoKeywordDO::getLibraryId, reqVO.getLibraryId())
                .likeIfPresent(GeoKeywordDO::getName, reqVO.getName())
                .orderByDesc(GeoKeywordDO::getId));
    }

}
