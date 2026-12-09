package cn.iocoder.yudao.module.geo.service.image;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.IMAGE_LIBRARY_NOT_EXISTS;

@Service
@Validated
public class GeoImageLibraryServiceImpl implements GeoImageLibraryService {

    @Resource
    private GeoImageLibraryMapper mapper;
    @Resource
    private GeoImageMapper imageMapper;

    @Override
    public Long create(GeoImageLibrarySaveReqVO createReqVO) {
        GeoImageLibraryDO obj = BeanUtils.toBean(createReqVO, GeoImageLibraryDO.class);
        if (obj.getImageCount() == null) {
            obj.setImageCount(0);
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoImageLibrarySaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoImageLibraryDO updateObj = BeanUtils.toBean(updateReqVO, GeoImageLibraryDO.class);
        if (updateObj.getImageCount() == null) {
            updateObj.setImageCount(0);
        }
        mapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        imageMapper.delete(new LambdaQueryWrapperX<GeoImageDO>().eq(GeoImageDO::getLibraryId, id));
        mapper.deleteById(id);
    }

    @Override
    public GeoImageLibraryDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoImageLibraryDO> getPage(GeoImageLibraryPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoImageLibraryDO validateExists(Long id) {
        if (id == null) {
            throw exception(IMAGE_LIBRARY_NOT_EXISTS);
        }
        GeoImageLibraryDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(IMAGE_LIBRARY_NOT_EXISTS);
        }
        return obj;
    }

}
