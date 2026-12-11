package cn.iocoder.yudao.module.geo.dal.mysql.article;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticlePageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Mapper
public interface GeoArticleMapper extends BaseMapperX<GeoArticleDO> {

    default PageResult<GeoArticleDO> selectPage(GeoArticlePageReqVO reqVO) {
        boolean trashed = Boolean.TRUE.equals(reqVO.getTrashed());
        LambdaQueryWrapperX<GeoArticleDO> wrapper = new LambdaQueryWrapperX<GeoArticleDO>()
                .eq(GeoArticleDO::getTrashed, trashed)
                .eqIfPresent(GeoArticleDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(GeoArticleDO::getAimonitorProjectId, reqVO.getAimonitorProjectId())
                .eqIfPresent(GeoArticleDO::getCategoryId, reqVO.getCategoryId())
                .eqIfPresent(GeoArticleDO::getAuthorId, reqVO.getAuthorId())
                .eqIfPresent(GeoArticleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(GeoArticleDO::getReviewStatus, reqVO.getReviewStatus())
                .eqIfPresent(GeoArticleDO::getLanguage, reqVO.getLanguage())
                .eqIfPresent(GeoArticleDO::getContentOrigin, reqVO.getContentOrigin())
                .orderByDesc(GeoArticleDO::getId);
        if (StrUtil.isNotBlank(reqVO.getSearch())) {
            String kw = reqVO.getSearch().trim();
            wrapper.and(w -> w.like(GeoArticleDO::getTitle, kw)
                    .or().like(GeoArticleDO::getKeywords, kw)
                    .or().like(GeoArticleDO::getExcerpt, kw));
        }
        return selectPage(reqVO, wrapper);
    }

    default List<GeoArticleDO> selectActiveByTaskIds(Collection<Long> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapperX<GeoArticleDO>()
                .in(GeoArticleDO::getTaskId, taskIds)
                .eq(GeoArticleDO::getTrashed, false));
    }

    default List<GeoArticleDO> selectActiveByAuthorIds(Collection<Long> authorIds) {
        if (authorIds == null || authorIds.isEmpty()) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapperX<GeoArticleDO>()
                .in(GeoArticleDO::getAuthorId, authorIds)
                .eq(GeoArticleDO::getTrashed, false));
    }

    default List<GeoArticleDO> selectAllActive() {
        return selectList(new LambdaQueryWrapperX<GeoArticleDO>()
                .eq(GeoArticleDO::getTrashed, false));
    }

    default long selectCountTrashed() {
        return selectCount(new LambdaQueryWrapperX<GeoArticleDO>()
                .eq(GeoArticleDO::getTrashed, true));
    }

    default long selectCountActiveByTaskAndDraft(Long taskId) {
        return selectCount(new LambdaQueryWrapperX<GeoArticleDO>()
                .eq(GeoArticleDO::getTaskId, taskId)
                .eq(GeoArticleDO::getTrashed, false)
                .eq(GeoArticleDO::getReviewStatus, GeoArticleDO.REVIEW_PENDING));
    }

    default long selectCountActiveCreatedSince(LocalDateTime since) {
        return selectCount(new LambdaQueryWrapperX<GeoArticleDO>()
                .eq(GeoArticleDO::getTrashed, false)
                .ge(GeoArticleDO::getCreateTime, since));
    }

    default int deleteAllTrashed() {
        return delete(new LambdaQueryWrapperX<GeoArticleDO>()
                .eq(GeoArticleDO::getTrashed, true));
    }

}
