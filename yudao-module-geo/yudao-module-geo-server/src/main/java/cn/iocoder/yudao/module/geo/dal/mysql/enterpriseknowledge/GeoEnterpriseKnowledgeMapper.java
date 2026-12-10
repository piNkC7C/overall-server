package cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgePageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoEnterpriseKnowledgeMapper extends BaseMapperX<GeoEnterpriseKnowledgeDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoEnterpriseKnowledgeDO> selectPage(GeoEnterpriseKnowledgePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoEnterpriseKnowledgeDO>()
                .likeIfPresent(GeoEnterpriseKnowledgeDO::getName, reqVO.getName())
                .eqIfPresent(GeoEnterpriseKnowledgeDO::getStatus, reqVO.getStatus())
                .orderByDesc(GeoEnterpriseKnowledgeDO::getUpdateTime)
                .orderByDesc(GeoEnterpriseKnowledgeDO::getId));
    }

}
