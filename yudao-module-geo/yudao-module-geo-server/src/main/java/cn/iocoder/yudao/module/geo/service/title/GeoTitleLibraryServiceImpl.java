package cn.iocoder.yudao.module.geo.service.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_LIBRARY_NOT_EXISTS;

@Service
@Validated
public class GeoTitleLibraryServiceImpl implements GeoTitleLibraryService {

    @Resource
    private GeoTitleLibraryMapper mapper;
    @Resource
    private GeoTitleMapper titleMapper;

    @Override
    public Long create(GeoTitleLibrarySaveReqVO createReqVO) {
        GeoTitleLibraryDO obj = BeanUtils.toBean(createReqVO, GeoTitleLibraryDO.class);
        if (obj.getTitleCount() == null) {
            obj.setTitleCount(0);
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoTitleLibrarySaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoTitleLibraryDO updateObj = BeanUtils.toBean(updateReqVO, GeoTitleLibraryDO.class);
        if (updateObj.getTitleCount() == null) {
            updateObj.setTitleCount(0);
        }
        mapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        titleMapper.delete(new LambdaQueryWrapperX<GeoTitleDO>().eq(GeoTitleDO::getLibraryId, id));
        mapper.deleteById(id);
    }

    @Override
    public GeoTitleLibraryDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoTitleLibraryDO> getPage(GeoTitleLibraryPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoTitleLibraryDO validateExists(Long id) {
        if (id == null) {
            throw exception(TITLE_LIBRARY_NOT_EXISTS);
        }
        GeoTitleLibraryDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(TITLE_LIBRARY_NOT_EXISTS);
        }
        return obj;
    }

}
