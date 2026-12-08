package cn.iocoder.yudao.module.geo.service.title;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_NOT_EXISTS;

@Service
@Validated
public class GeoTitleServiceImpl implements GeoTitleService {

    @Resource
    private GeoTitleMapper mapper;

    @Override
    public Long create(GeoTitleSaveReqVO createReqVO) {
        GeoTitleDO obj = BeanUtils.toBean(createReqVO, GeoTitleDO.class);

        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoTitleSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoTitleDO updateObj = BeanUtils.toBean(updateReqVO, GeoTitleDO.class);

        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoTitleDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoTitleDO> getPage(GeoTitlePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoTitleDO validateExists(Long id) {
        if (id == null) {
            throw exception(TITLE_NOT_EXISTS);
        }
        GeoTitleDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(TITLE_NOT_EXISTS);
        }
        return obj;
    }

}
