package cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeRevisionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoEnterpriseKnowledgeRevisionMapper extends BaseMapperX<GeoEnterpriseKnowledgeRevisionDO> {

    default List<GeoEnterpriseKnowledgeRevisionDO> selectListByProjectId(Long projectId) {
        return selectList(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeRevisionDO>()
                .eq(GeoEnterpriseKnowledgeRevisionDO::getProjectId, projectId)
                .orderByDesc(GeoEnterpriseKnowledgeRevisionDO::getId));
    }

    default void deleteByProjectId(Long projectId) {
        delete(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeRevisionDO>()
                .eq(GeoEnterpriseKnowledgeRevisionDO::getProjectId, projectId));
    }

}
