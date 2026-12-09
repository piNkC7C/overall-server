package cn.iocoder.yudao.module.geo.service.title;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitlePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleSaveReqVO;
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
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_NOT_EXISTS;

@Service
@Validated
public class GeoTitleServiceImpl implements GeoTitleService {

    @Resource
    private GeoTitleMapper mapper;
    @Resource
    private GeoTitleLibraryMapper libraryMapper;

    @Override
    public Long create(GeoTitleSaveReqVO createReqVO) {
        validateLibraryExists(createReqVO.getLibraryId());
        GeoTitleDO obj = BeanUtils.toBean(createReqVO, GeoTitleDO.class);
        if (obj.getIsAiGenerated() == null) {
            obj.setIsAiGenerated(false);
        }
        mapper.insert(obj);
        refreshLibraryCount(createReqVO.getLibraryId());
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
        GeoTitleDO obj = validateExists(id);
        mapper.deleteById(id);
        refreshLibraryCount(obj.getLibraryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteList(java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        java.util.List<GeoTitleDO> rows = mapper.selectByIds(ids);
        if (rows.isEmpty()) {
            return;
        }
        mapper.deleteByIds(ids);
        rows.stream()
                .map(GeoTitleDO::getLibraryId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .forEach(this::refreshLibraryCount);
    }

    @Override
    public GeoTitleDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoTitleDO> getPage(GeoTitlePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importLines(GeoTitleImportReqVO importReqVO) {
        validateLibraryExists(importReqVO.getLibraryId());
        int created = 0;
        for (String raw : importReqVO.getContent().split("\\R")) {
            String title = StrUtil.trim(raw);
            if (StrUtil.isEmpty(title)) {
                continue;
            }
            GeoTitleDO obj = new GeoTitleDO();
            obj.setLibraryId(importReqVO.getLibraryId());
            obj.setTitle(title);
            obj.setIsAiGenerated(false);
            mapper.insert(obj);
            created++;
        }
        refreshLibraryCount(importReqVO.getLibraryId());
        return created;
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

    private void validateLibraryExists(Long libraryId) {
        if (libraryId == null || libraryMapper.selectById(libraryId) == null) {
            throw exception(TITLE_LIBRARY_NOT_EXISTS);
        }
    }

    private void refreshLibraryCount(Long libraryId) {
        if (libraryId == null) {
            return;
        }
        Long count = mapper.selectCount(GeoTitleDO::getLibraryId, libraryId);
        GeoTitleLibraryDO update = new GeoTitleLibraryDO();
        update.setId(libraryId);
        update.setTitleCount(count == null ? 0 : count.intValue());
        libraryMapper.updateById(update);
    }

}
