package cn.iocoder.yudao.module.geo.dal.mysql.author;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoAuthorMapper extends BaseMapperX<GeoAuthorDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoAuthorDO> selectPage(GeoAuthorPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoAuthorDO>()
                .likeIfPresent(GeoAuthorDO::getName, reqVO.getName())
                .orderByDesc(GeoAuthorDO::getId));
    }

}
