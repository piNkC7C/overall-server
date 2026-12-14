package cn.iocoder.yudao.module.geo.dal.mysql.article;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoArticleRevisionMapper extends BaseMapperX<GeoArticleRevisionDO> {

    default List<GeoArticleRevisionDO> selectListByArticleId(Long articleId) {
        return selectList(new LambdaQueryWrapperX<GeoArticleRevisionDO>()
                .eq(GeoArticleRevisionDO::getArticleId, articleId)
                .orderByDesc(GeoArticleRevisionDO::getId));
    }

    default void clearPublishedFlag(Long articleId) {
        List<GeoArticleRevisionDO> rows = selectList(new LambdaQueryWrapperX<GeoArticleRevisionDO>()
                .eq(GeoArticleRevisionDO::getArticleId, articleId)
                .eq(GeoArticleRevisionDO::getPublishedToLibrary, true));
        for (GeoArticleRevisionDO row : rows) {
            GeoArticleRevisionDO update = new GeoArticleRevisionDO();
            update.setId(row.getId());
            update.setPublishedToLibrary(false);
            updateById(update);
        }
    }

    default void deleteByArticleId(Long articleId) {
        delete(new LambdaQueryWrapperX<GeoArticleRevisionDO>()
                .eq(GeoArticleRevisionDO::getArticleId, articleId));
    }

}
