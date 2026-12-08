package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_NOT_EXISTS;

@Service
@Validated
public class GeoKeywordServiceImpl implements GeoKeywordService {

    @Resource
    private GeoKeywordMapper mapper;

    @Override
    public Long create(GeoKeywordSaveReqVO createReqVO) {
        GeoKeywordDO obj = BeanUtils.toBean(createReqVO, GeoKeywordDO.class);

        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoKeywordSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoKeywordDO updateObj = BeanUtils.toBean(updateReqVO, GeoKeywordDO.class);

        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoKeywordDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoKeywordDO> getPage(GeoKeywordPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoKeywordDO validateExists(Long id) {
        if (id == null) {
            throw exception(KEYWORD_NOT_EXISTS);
        }
        GeoKeywordDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(KEYWORD_NOT_EXISTS);
        }
        return obj;
    }

}
