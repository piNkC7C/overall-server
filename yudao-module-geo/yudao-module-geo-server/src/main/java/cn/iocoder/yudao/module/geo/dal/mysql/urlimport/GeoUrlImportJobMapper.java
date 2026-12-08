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
        return selectList(new LambdaQueryWrapperX<GeoUrlImportJobDO>()
                .eq(GeoUrlImportJobDO::getStatus, "queued")
                .orderByAsc(GeoUrlImportJobDO::getId)
                .last("LIMIT " + limit));
    }

}
