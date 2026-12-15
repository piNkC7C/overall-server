package cn.iocoder.yudao.module.geo.dal.mysql.publish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.GeoPublishJobPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoPublishJobDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoPublishJobMapper extends BaseMapperX<GeoPublishJobDO> {

    default PageResult<GeoPublishJobDO> selectPage(GeoPublishJobPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoPublishJobDO>()
                .eqIfPresent(GeoPublishJobDO::getStatus, reqVO.getStatus())
                .eqIfPresent(GeoPublishJobDO::getTriggerType, reqVO.getTriggerType())
                .betweenIfPresent(GeoPublishJobDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(GeoPublishJobDO::getId));
    }

}
