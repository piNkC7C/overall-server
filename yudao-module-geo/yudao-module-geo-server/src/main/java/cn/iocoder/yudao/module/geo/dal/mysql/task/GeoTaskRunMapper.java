package cn.iocoder.yudao.module.geo.dal.mysql.task;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskRunDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoTaskRunMapper extends BaseMapperX<GeoTaskRunDO> {

    default List<GeoTaskRunDO> selectListByTaskId(Long taskId, int limit) {
        return selectList(new LambdaQueryWrapperX<GeoTaskRunDO>()
                .eq(GeoTaskRunDO::getTaskId, taskId)
                .orderByDesc(GeoTaskRunDO::getId)
                .last("LIMIT " + Math.max(1, Math.min(limit, 100))));
    }

    default int deleteByTaskId(Long taskId) {
        return delete(new LambdaQueryWrapperX<GeoTaskRunDO>()
                .eq(GeoTaskRunDO::getTaskId, taskId));
    }

}
