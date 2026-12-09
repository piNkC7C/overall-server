package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_LIBRARY_NOT_EXISTS;

@Service
@Validated
public class GeoKeywordLibraryServiceImpl implements GeoKeywordLibraryService {

    @Resource
    private GeoKeywordLibraryMapper mapper;
    @Resource
    private GeoKeywordMapper keywordMapper;

    @Override
    public Long create(GeoKeywordLibrarySaveReqVO createReqVO) {
        GeoKeywordLibraryDO obj = BeanUtils.toBean(createReqVO, GeoKeywordLibraryDO.class);
        if (obj.getKeywordCount() == null) {
            obj.setKeywordCount(0);
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoKeywordLibrarySaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoKeywordLibraryDO updateObj = BeanUtils.toBean(updateReqVO, GeoKeywordLibraryDO.class);
        if (updateObj.getKeywordCount() == null) {
            updateObj.setKeywordCount(0);
        }
        mapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        keywordMapper.delete(new LambdaQueryWrapperX<GeoKeywordDO>().eq(GeoKeywordDO::getLibraryId, id));
        mapper.deleteById(id);
    }

    @Override
    public GeoKeywordLibraryDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoKeywordLibraryDO> getPage(GeoKeywordLibraryPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoKeywordLibraryDO validateExists(Long id) {
        if (id == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }
        GeoKeywordLibraryDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }
        return obj;
    }

}
