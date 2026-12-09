package cn.iocoder.yudao.module.geo.service.keyword;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordSaveReqVO;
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
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_NOT_EXISTS;

@Service
@Validated
public class GeoKeywordServiceImpl implements GeoKeywordService {

    @Resource
    private GeoKeywordMapper mapper;
    @Resource
    private GeoKeywordLibraryMapper libraryMapper;

    @Override
    public Long create(GeoKeywordSaveReqVO createReqVO) {
        validateLibraryExists(createReqVO.getLibraryId());
        GeoKeywordDO obj = BeanUtils.toBean(createReqVO, GeoKeywordDO.class);
        mapper.insert(obj);
        refreshLibraryCount(createReqVO.getLibraryId());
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
        GeoKeywordDO obj = validateExists(id);
        mapper.deleteById(id);
        refreshLibraryCount(obj.getLibraryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteList(java.util.List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        java.util.List<GeoKeywordDO> existing = mapper.selectByIds(ids);
        if (CollUtil.isEmpty(existing)) {
            return;
        }
        mapper.deleteByIds(ids);
        existing.stream()
                .map(GeoKeywordDO::getLibraryId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .forEach(this::refreshLibraryCount);
    }

    @Override
    public GeoKeywordDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoKeywordDO> getPage(GeoKeywordPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importLines(GeoKeywordImportReqVO importReqVO) {
        validateLibraryExists(importReqVO.getLibraryId());
        int created = 0;
        for (String raw : importReqVO.getContent().split("\\R")) {
            String name = StrUtil.trim(raw);
            if (StrUtil.isEmpty(name)) {
                continue;
            }
            GeoKeywordDO obj = new GeoKeywordDO();
            obj.setLibraryId(importReqVO.getLibraryId());
            obj.setName(name);
            mapper.insert(obj);
            created++;
        }
        refreshLibraryCount(importReqVO.getLibraryId());
        return created;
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

    private void validateLibraryExists(Long libraryId) {
        if (libraryId == null || libraryMapper.selectById(libraryId) == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }
    }

    private void refreshLibraryCount(Long libraryId) {
        if (libraryId == null) {
            return;
        }
        Long count = mapper.selectCount(GeoKeywordDO::getLibraryId, libraryId);
        GeoKeywordLibraryDO update = new GeoKeywordLibraryDO();
        update.setId(libraryId);
        update.setKeywordCount(count == null ? 0 : count.intValue());
        libraryMapper.updateById(update);
    }

}
