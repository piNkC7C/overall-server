package cn.iocoder.yudao.module.geo.dal.mysql.urlimport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.urlimport.GeoUrlImportJobLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoUrlImportJobLogMapper extends BaseMapperX<GeoUrlImportJobLogDO> {

    default List<GeoUrlImportJobLogDO> selectListByJobId(Long jobId) {
        return selectList(new LambdaQueryWrapperX<GeoUrlImportJobLogDO>()
                .eq(GeoUrlImportJobLogDO::getJobId, jobId)
                .orderByAsc(GeoUrlImportJobLogDO::getId));
    }

}
