package cn.iocoder.yudao.module.geo.service.author;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.AUTHOR_NOT_EXISTS;

@Service
@Validated
public class GeoAuthorServiceImpl implements GeoAuthorService {

    @Resource
    private GeoAuthorMapper mapper;

    @Override
    public Long create(GeoAuthorSaveReqVO createReqVO) {
        GeoAuthorDO obj = BeanUtils.toBean(createReqVO, GeoAuthorDO.class);

        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoAuthorSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoAuthorDO updateObj = BeanUtils.toBean(updateReqVO, GeoAuthorDO.class);

        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoAuthorDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoAuthorDO> getPage(GeoAuthorPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoAuthorDO validateExists(Long id) {
        if (id == null) {
            throw exception(AUTHOR_NOT_EXISTS);
        }
        GeoAuthorDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(AUTHOR_NOT_EXISTS);
        }
        return obj;
    }

}
