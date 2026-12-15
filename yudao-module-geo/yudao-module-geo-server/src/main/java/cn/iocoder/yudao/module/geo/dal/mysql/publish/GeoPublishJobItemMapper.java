package cn.iocoder.yudao.module.geo.dal.mysql.publish;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoPublishJobItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoPublishJobItemMapper extends BaseMapperX<GeoPublishJobItemDO> {

    default List<GeoPublishJobItemDO> selectByJobId(Long jobId) {
        return selectList(new LambdaQueryWrapperX<GeoPublishJobItemDO>()
                .eq(GeoPublishJobItemDO::getJobId, jobId)
                .orderByAsc(GeoPublishJobItemDO::getSort)
                .orderByAsc(GeoPublishJobItemDO::getId));
    }

    default GeoPublishJobItemDO selectLatestByArticleId(Long articleId) {
        return selectOne(new LambdaQueryWrapperX<GeoPublishJobItemDO>()
                .eq(GeoPublishJobItemDO::getArticleId, articleId)
                .orderByDesc(GeoPublishJobItemDO::getJobId)
                .orderByDesc(GeoPublishJobItemDO::getId)
                .last("LIMIT 1"));
    }

}
