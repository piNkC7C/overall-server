package cn.iocoder.yudao.module.geo.dal.mysql.urlimport;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.urlimport.vo.GeoUrlImportJobPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoUrlImportJobMapper extends BaseMapperX<GeoUrlImportJobDO> {

    default PageResult<GeoUrlImportJobDO> selectPage(GeoUrlImportJobPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoUrlImportJobDO>()
                .likeIfPresent(GeoUrlImportJobDO::getProjectName, reqVO.getProjectName())
                .eqIfPresent(GeoUrlImportJobDO::getStatus, reqVO.getStatus())
                .orderByDesc(GeoUrlImportJobDO::getId));
    }

    default List<GeoUrlImportJobDO> selectQueued(int limit) {
        // 跳过演示冻结任务（options_json.demo_frozen=true），避免被 Scheduler / Job 推进
        return selectList(new LambdaQueryWrapperX<GeoUrlImportJobDO>()
                .eq(GeoUrlImportJobDO::getStatus, "queued")
                .and(w -> w.isNull(GeoUrlImportJobDO::getOptionsJson)
                        .or()
                        .notLike(GeoUrlImportJobDO::getOptionsJson, "%\"demo_frozen\":true%"))
                .orderByAsc(GeoUrlImportJobDO::getId)
                .last("LIMIT " + limit));
    }

    default List<GeoUrlImportJobDO> selectActiveJobs(int limit) {
        // 查询进行中（queued/running）且非演示冻结的任务，供定时同步算法进度与结果
        return selectList(new LambdaQueryWrapperX<GeoUrlImportJobDO>()
                .in(GeoUrlImportJobDO::getStatus, List.of("queued", "running"))
                .and(w -> w.isNull(GeoUrlImportJobDO::getOptionsJson)
                        .or()
                        .notLike(GeoUrlImportJobDO::getOptionsJson, "%\"demo_frozen\":true%"))
                .orderByAsc(GeoUrlImportJobDO::getId)
                .last("LIMIT " + limit));
    }

    default Long selectCountByStatus(String status) {
        return selectCount(new LambdaQueryWrapperX<GeoUrlImportJobDO>()
                .eq(GeoUrlImportJobDO::getStatus, status));
    }

    default Long selectCountInStatuses(java.util.Collection<String> statuses) {
        return selectCount(new LambdaQueryWrapperX<GeoUrlImportJobDO>()
                .in(GeoUrlImportJobDO::getStatus, statuses));
    }

}
