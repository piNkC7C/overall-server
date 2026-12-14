package cn.iocoder.yudao.module.geo.dal.mysql.article;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleRevisionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoArticleRevisionMapper extends BaseMapperX<GeoArticleRevisionDO> {

    default List<GeoArticleRevisionDO> selectListByDraftId(Long draftId) {
        return selectList(new LambdaQueryWrapperX<GeoArticleRevisionDO>()
                .eq(GeoArticleRevisionDO::getDraftId, draftId)
                .orderByDesc(GeoArticleRevisionDO::getId));
    }

    default void clearPublishedFlag(Long draftId) {
        List<GeoArticleRevisionDO> rows = selectList(new LambdaQueryWrapperX<GeoArticleRevisionDO>()
                .eq(GeoArticleRevisionDO::getDraftId, draftId)
                .eq(GeoArticleRevisionDO::getPublishedToLibrary, true));
        for (GeoArticleRevisionDO row : rows) {
            GeoArticleRevisionDO update = new GeoArticleRevisionDO();
            update.setId(row.getId());
            update.setPublishedToLibrary(false);
            updateById(update);
        }
    }

    default void deleteByDraftId(Long draftId) {
        delete(new LambdaQueryWrapperX<GeoArticleRevisionDO>()
                .eq(GeoArticleRevisionDO::getDraftId, draftId));
    }

}
