package cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeSourceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoEnterpriseKnowledgeSourceMapper extends BaseMapperX<GeoEnterpriseKnowledgeSourceDO> {

    default List<GeoEnterpriseKnowledgeSourceDO> selectListByProjectId(Long projectId) {
        return selectList(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeSourceDO>()
                .eq(GeoEnterpriseKnowledgeSourceDO::getProjectId, projectId)
                .orderByAsc(GeoEnterpriseKnowledgeSourceDO::getId));
    }

    default void deleteByProjectId(Long projectId) {
        delete(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeSourceDO>()
                .eq(GeoEnterpriseKnowledgeSourceDO::getProjectId, projectId));
    }

}
