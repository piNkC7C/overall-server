package cn.iocoder.yudao.module.geo.dal.mysql.aimodel;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoAiModelMapper extends BaseMapperX<GeoAiModelDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoAiModelDO> selectPage(GeoAiModelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoAiModelDO>()
                .likeIfPresent(GeoAiModelDO::getName, reqVO.getName())
                .eqIfPresent(GeoAiModelDO::getModelType, reqVO.getModelType())
                .eqIfPresent(GeoAiModelDO::getStatus, reqVO.getStatus())
                .orderByDesc(GeoAiModelDO::getId));
    }

}
