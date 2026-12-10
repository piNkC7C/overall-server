package cn.iocoder.yudao.module.geo.dal.mysql.knowledge;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBasePageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoKnowledgeBaseMapper extends BaseMapperX<GeoKnowledgeBaseDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoKnowledgeBaseDO> selectPage(GeoKnowledgeBasePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoKnowledgeBaseDO>()
                .likeIfPresent(GeoKnowledgeBaseDO::getName, reqVO.getName())
                .eqIfPresent(GeoKnowledgeBaseDO::getAimonitorProjectId, reqVO.getAimonitorProjectId())
                .orderByDesc(GeoKnowledgeBaseDO::getId));
    }

    default List<GeoKnowledgeBaseDO> selectListForSummary(Long aimonitorProjectId, String name) {
        return selectList(new LambdaQueryWrapperX<GeoKnowledgeBaseDO>()
                .likeIfPresent(GeoKnowledgeBaseDO::getName, name)
                .eqIfPresent(GeoKnowledgeBaseDO::getAimonitorProjectId, aimonitorProjectId));
    }

}
