package cn.iocoder.yudao.module.geo.dal.mysql.keyword;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoQuestionTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GeoQuestionTemplateMapper extends BaseMapperX<GeoQuestionTemplateDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator */
    default List<GeoQuestionTemplateDO> selectListOrdered() {
        return selectList(new LambdaQueryWrapperX<GeoQuestionTemplateDO>()
                .orderByAsc(GeoQuestionTemplateDO::getSortOrder)
                .orderByDesc(GeoQuestionTemplateDO::getId));
    }

}
