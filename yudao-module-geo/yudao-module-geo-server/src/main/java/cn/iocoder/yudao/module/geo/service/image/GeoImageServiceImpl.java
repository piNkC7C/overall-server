package cn.iocoder.yudao.module.geo.service.image;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImagePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.IMAGE_NOT_EXISTS;

@Service
@Validated
public class GeoImageServiceImpl implements GeoImageService {

    @Resource
    private GeoImageMapper mapper;

    @Override
    public Long create(GeoImageSaveReqVO createReqVO) {
        GeoImageDO obj = BeanUtils.toBean(createReqVO, GeoImageDO.class);

        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoImageSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoImageDO updateObj = BeanUtils.toBean(updateReqVO, GeoImageDO.class);

        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoImageDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoImageDO> getPage(GeoImagePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoImageDO validateExists(Long id) {
        if (id == null) {
            throw exception(IMAGE_NOT_EXISTS);
        }
        GeoImageDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(IMAGE_NOT_EXISTS);
        }
        return obj;
    }

}
