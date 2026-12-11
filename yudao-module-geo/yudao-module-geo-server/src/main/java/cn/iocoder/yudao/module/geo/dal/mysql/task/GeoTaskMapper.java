package cn.iocoder.yudao.module.geo.dal.mysql.task;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.task.vo.GeoTaskPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface GeoTaskMapper extends BaseMapperX<GeoTaskDO> {

    default PageResult<GeoTaskDO> selectPage(GeoTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoTaskDO>()
                .likeIfPresent(GeoTaskDO::getName, reqVO.getName())
                .eqIfPresent(GeoTaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(GeoTaskDO::getAimonitorProjectId, reqVO.getAimonitorProjectId())
                .eqIfPresent(GeoTaskDO::getTitleLibraryId, reqVO.getTitleLibraryId())
                .orderByDesc(GeoTaskDO::getId));
    }

    default List<GeoTaskDO> selectDueActiveTasks(LocalDateTime now, int limit) {
        return selectList(new LambdaQueryWrapperX<GeoTaskDO>()
                .eq(GeoTaskDO::getStatus, GeoTaskDO.STATUS_ACTIVE)
                .and(w -> w.isNull(GeoTaskDO::getNextRunTime).or().le(GeoTaskDO::getNextRunTime, now))
                .orderByAsc(GeoTaskDO::getNextRunTime)
                .orderByAsc(GeoTaskDO::getId)
                .last("LIMIT " + Math.max(1, Math.min(limit, 50))));
    }

    default long selectCountByStatus(String status) {
        return selectCount(new LambdaQueryWrapperX<GeoTaskDO>()
                .eq(GeoTaskDO::getStatus, status));
    }

    default long selectCountByPromptId(Long promptId) {
        if (promptId == null) {
            return 0L;
        }
        return selectCount(new LambdaQueryWrapperX<GeoTaskDO>()
                .eq(GeoTaskDO::getPromptId, promptId));
    }

    default List<GeoTaskDO> selectListByPromptIds(java.util.Collection<Long> promptIds) {
        if (promptIds == null || promptIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<GeoTaskDO>()
                .in(GeoTaskDO::getPromptId, promptIds));
    }

    default List<GeoTaskDO> selectListWithPresetKey() {
        return selectList(new LambdaQueryWrapperX<GeoTaskDO>()
                .isNotNull(GeoTaskDO::getPromptPresetKey)
                .ne(GeoTaskDO::getPromptPresetKey, ""));
    }

    default void clearPromptId(Long id) {
        update(null, new LambdaUpdateWrapper<GeoTaskDO>()
                .eq(GeoTaskDO::getId, id)
                .set(GeoTaskDO::getPromptId, null));
    }

}
