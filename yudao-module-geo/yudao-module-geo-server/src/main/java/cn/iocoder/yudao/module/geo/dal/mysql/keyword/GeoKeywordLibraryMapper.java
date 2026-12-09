package cn.iocoder.yudao.module.geo.dal.mysql.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoKeywordLibraryMapper extends BaseMapperX<GeoKeywordLibraryDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoKeywordLibraryDO> selectPage(GeoKeywordLibraryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoKeywordLibraryDO>()
                .likeIfPresent(GeoKeywordLibraryDO::getName, reqVO.getName())
                .eqIfPresent(GeoKeywordLibraryDO::getAimonitorProjectId, reqVO.getAimonitorProjectId())
                .orderByDesc(GeoKeywordLibraryDO::getId));
    }

    /** 按筛选条件拉取库列表（用于指标汇总） */
    default List<GeoKeywordLibraryDO> selectListByFilter(Long aimonitorProjectId, String name) {
        return selectList(new LambdaQueryWrapperX<GeoKeywordLibraryDO>()
                .likeIfPresent(GeoKeywordLibraryDO::getName, name)
                .eqIfPresent(GeoKeywordLibraryDO::getAimonitorProjectId, aimonitorProjectId)
                .orderByDesc(GeoKeywordLibraryDO::getId));
    }

}
