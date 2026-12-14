package cn.iocoder.yudao.module.geo.dal.mysql.article;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.article.vo.GeoArticleDraftPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDraftDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Mapper
public interface GeoArticleDraftMapper extends BaseMapperX<GeoArticleDraftDO> {

    default PageResult<GeoArticleDraftDO> selectPage(GeoArticleDraftPageReqVO reqVO) {
        LambdaQueryWrapperX<GeoArticleDraftDO> wrapper = new LambdaQueryWrapperX<GeoArticleDraftDO>()
                .eqIfPresent(GeoArticleDraftDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(GeoArticleDraftDO::getAuthorId, reqVO.getAuthorId())
                .orderByDesc(GeoArticleDraftDO::getId);
        if (StrUtil.isNotBlank(reqVO.getSearch())) {
            String kw = reqVO.getSearch().trim();
            wrapper.and(w -> w.like(GeoArticleDraftDO::getTitle, kw)
                    .or().like(GeoArticleDraftDO::getKeywords, kw)
                    .or().like(GeoArticleDraftDO::getExcerpt, kw));
        }
        if (Boolean.TRUE.equals(reqVO.getUnpublishedOnly())) {
            wrapper.isNull(GeoArticleDraftDO::getLibraryArticleId);
        }
        return selectPage(reqVO, wrapper);
    }

    default List<GeoArticleDraftDO> selectByTaskIds(Collection<Long> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapperX<GeoArticleDraftDO>()
                .in(GeoArticleDraftDO::getTaskId, taskIds));
    }

    /** 该任务占用草稿池名额的数量（未入内容库） */
    default long selectUnpublishedCountByTask(Long taskId) {
        return selectCount(new LambdaQueryWrapperX<GeoArticleDraftDO>()
                .eq(GeoArticleDraftDO::getTaskId, taskId)
                .isNull(GeoArticleDraftDO::getLibraryArticleId));
    }

    default long selectCountCreatedSince(LocalDateTime since) {
        return selectCount(new LambdaQueryWrapperX<GeoArticleDraftDO>()
                .ge(GeoArticleDraftDO::getCreateTime, since));
    }

    default List<GeoArticleDraftDO> selectAll() {
        return selectList(new LambdaQueryWrapperX<>());
    }

    /** 内容库进回收站/硬删时解绑草稿发布指针，回到「未入内容库」 */
    default int clearLibraryArticleBind(Long libraryArticleId) {
        if (libraryArticleId == null) {
            return 0;
        }
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<GeoArticleDraftDO>()
                .eq("library_article_id", libraryArticleId)
                .set("library_article_id", null)
                .set("published_revision_id", null));
    }

    /** 单草稿显式解绑（发布前发现目标已失效） */
    default int clearLibraryBindByDraftId(Long draftId) {
        if (draftId == null) {
            return 0;
        }
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<GeoArticleDraftDO>()
                .eq("id", draftId)
                .set("library_article_id", null)
                .set("published_revision_id", null));
    }

}
