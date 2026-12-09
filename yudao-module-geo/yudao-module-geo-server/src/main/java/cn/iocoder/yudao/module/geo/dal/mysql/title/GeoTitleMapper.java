package cn.iocoder.yudao.module.geo.dal.mysql.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitlePageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoTitleMapper extends BaseMapperX<GeoTitleDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default PageResult<GeoTitleDO> selectPage(GeoTitlePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<GeoTitleDO>()
                .eqIfPresent(GeoTitleDO::getLibraryId, reqVO.getLibraryId())
                .likeIfPresent(GeoTitleDO::getTitle, reqVO.getTitle())
                .eqIfPresent(GeoTitleDO::getIsAiGenerated, reqVO.getIsAiGenerated())
                .eqIfPresent(GeoTitleDO::getTemplateType, reqVO.getTemplateType())
                .orderByDesc(GeoTitleDO::getId));
    }

}
