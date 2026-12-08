package cn.iocoder.yudao.module.geo.dal.mysql.knowledge;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeChunkDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoKnowledgeChunkMapper extends BaseMapperX<GeoKnowledgeChunkDO> {

    default List<GeoKnowledgeChunkDO> selectListByKnowledgeBaseId(Long knowledgeBaseId) {
        return selectList(new LambdaQueryWrapperX<GeoKnowledgeChunkDO>()
                .eq(GeoKnowledgeChunkDO::getKnowledgeBaseId, knowledgeBaseId)
                .orderByAsc(GeoKnowledgeChunkDO::getChunkIndex));
    }

    default void deleteByKnowledgeBaseId(Long knowledgeBaseId) {
        delete(new LambdaQueryWrapperX<GeoKnowledgeChunkDO>()
                .eq(GeoKnowledgeChunkDO::getKnowledgeBaseId, knowledgeBaseId));
    }

    default Long selectCountByTenant() {
        return selectCount();
    }

    default Long selectVectorizedCount() {
        return selectCount(new LambdaQueryWrapperX<GeoKnowledgeChunkDO>()
                .isNotNull(GeoKnowledgeChunkDO::getEmbeddingModelId)
                .gt(GeoKnowledgeChunkDO::getEmbeddingDimensions, 0));
    }

}
