package cn.iocoder.yudao.module.geo.service.image;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageImportReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImagePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.IMAGE_LIBRARY_NOT_EXISTS;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.IMAGE_NOT_EXISTS;

@Service
@Validated
public class GeoImageServiceImpl implements GeoImageService {

    @Resource
    private GeoImageMapper mapper;
    @Resource
    private GeoImageLibraryMapper libraryMapper;

    @Override
    public Long create(GeoImageSaveReqVO createReqVO) {
        validateLibraryExists(createReqVO.getLibraryId());
        GeoImageDO obj = BeanUtils.toBean(createReqVO, GeoImageDO.class);
        obj.setName(StrUtil.trim(obj.getName()));
        obj.setUrl(StrUtil.trim(obj.getUrl()));
        obj.setMimeType(StrUtil.nullToEmpty(StrUtil.trim(obj.getMimeType())));
        if (obj.getFileSize() == null || obj.getFileSize() < 0) {
            obj.setFileSize(0L);
        }
        if (obj.getWidth() == null || obj.getWidth() < 0) {
            obj.setWidth(0);
        }
        if (obj.getHeight() == null || obj.getHeight() < 0) {
            obj.setHeight(0);
        }
        mapper.insert(obj);
        refreshLibraryCount(createReqVO.getLibraryId());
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
        GeoImageDO obj = validateExists(id);
        mapper.deleteById(id);
        refreshLibraryCount(obj.getLibraryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return 0;
        }
        List<GeoImageDO> existing = mapper.selectBatchIds(ids);
        if (CollUtil.isEmpty(existing)) {
            return 0;
        }
        Set<Long> affectedLibraryIds = new LinkedHashSet<>();
        List<Long> existingIds = existing.stream()
                .peek(img -> {
                    if (img.getLibraryId() != null) {
                        affectedLibraryIds.add(img.getLibraryId());
                    }
                })
                .map(GeoImageDO::getId)
                .toList();
        mapper.deleteBatchIds(existingIds);
        for (Long libId : affectedLibraryIds) {
            refreshLibraryCount(libId);
        }
        return existingIds.size();
    }

    @Override
    public GeoImageDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoImageDO> getPage(GeoImagePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importLines(GeoImageImportReqVO importReqVO) {
        validateLibraryExists(importReqVO.getLibraryId());
        int created = 0;
        for (String raw : importReqVO.getContent().split("\\R")) {
            String line = StrUtil.trim(raw);
            if (StrUtil.isEmpty(line)) {
                continue;
            }
            String name;
            String url;
            int sep = line.indexOf('|');
            if (sep >= 0) {
                name = StrUtil.trim(line.substring(0, sep));
                url = StrUtil.trim(line.substring(sep + 1));
            } else {
                url = line;
                name = StrUtil.subAfter(url, '/', true);
                if (StrUtil.isEmpty(name)) {
                    name = url;
                }
            }
            if (StrUtil.isEmpty(name) || StrUtil.isEmpty(url)) {
                continue;
            }
            GeoImageDO obj = new GeoImageDO();
            obj.setLibraryId(importReqVO.getLibraryId());
            obj.setName(name);
            obj.setUrl(url);
            mapper.insert(obj);
            created++;
        }
        refreshLibraryCount(importReqVO.getLibraryId());
        return created;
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

    private void validateLibraryExists(Long libraryId) {
        if (libraryId == null || libraryMapper.selectById(libraryId) == null) {
            throw exception(IMAGE_LIBRARY_NOT_EXISTS);
        }
    }

    private void refreshLibraryCount(Long libraryId) {
        if (libraryId == null) {
            return;
        }
        Long count = mapper.selectCount(GeoImageDO::getLibraryId, libraryId);
        GeoImageLibraryDO update = new GeoImageLibraryDO();
        update.setId(libraryId);
        update.setImageCount(count == null ? 0 : count.intValue());
        libraryMapper.updateById(update);
    }

}
