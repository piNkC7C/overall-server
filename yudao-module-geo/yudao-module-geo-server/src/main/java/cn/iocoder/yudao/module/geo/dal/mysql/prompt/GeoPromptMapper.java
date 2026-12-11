package cn.iocoder.yudao.module.geo.dal.mysql.prompt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.prompt.GeoPromptDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoPromptMapper extends BaseMapperX<GeoPromptDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoPromptDO> selectPage(GeoPromptPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoPromptDO>()
                .likeIfPresent(GeoPromptDO::getName, reqVO.getName())
                .eqIfPresent(GeoPromptDO::getScene, reqVO.getScene())
                .eqIfPresent(GeoPromptDO::getStatus, reqVO.getStatus())
                .orderByDesc(GeoPromptDO::getId));
    }

    default GeoPromptDO selectFirstByName(String name) {
        return selectOne(new LambdaQueryWrapperX<GeoPromptDO>()
                .eq(GeoPromptDO::getName, name)
                .orderByAsc(GeoPromptDO::getId)
                .last("LIMIT 1"));
    }

}
