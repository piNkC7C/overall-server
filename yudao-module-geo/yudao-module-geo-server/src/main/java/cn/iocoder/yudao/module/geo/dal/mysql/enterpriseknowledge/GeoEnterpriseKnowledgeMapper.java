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

    /** 知识库删除时解绑资料整理项目上的发布指针 */
    default int clearPublishedKnowledgeBaseId(Long knowledgeBaseId) {
        if (knowledgeBaseId == null) {
            return 0;
        }
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<GeoEnterpriseKnowledgeDO>()
                .eq("published_knowledge_base_id", knowledgeBaseId)
                .set("published_knowledge_base_id", null));
    }

}
