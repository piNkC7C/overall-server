package cn.iocoder.yudao.module.geo.dal.mysql.author;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorPageReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeoAuthorMapper extends BaseMapperX<GeoAuthorDO> {

    /** 租户共享：仅按租户插件裁切，不按 creator；搜索词同时匹配姓名、邮箱、简介 */
    default PageResult<GeoAuthorDO> selectPage(GeoAuthorPageReqVO reqVO) {
        LambdaQueryWrapperX<GeoAuthorDO> wrapper = new LambdaQueryWrapperX<>();
        String keyword = StrUtil.trim(reqVO.getName());
        if (StrUtil.isNotEmpty(keyword)) {
            wrapper.and(w -> w.like(GeoAuthorDO::getName, keyword)
                    .or().like(GeoAuthorDO::getEmail, keyword)
                    .or().like(GeoAuthorDO::getBio, keyword));
        }
        wrapper.orderByDesc(GeoAuthorDO::getId);
        return selectPage(reqVO, wrapper);
    }

}
