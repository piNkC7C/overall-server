package cn.iocoder.yudao.module.geo.service.image;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.image.vo.GeoImageLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        obj.setName(StrUtil.trim(obj.getName()));
        obj.setDescription(StrUtil.nullToEmpty(StrUtil.trim(obj.getDescription())));
        obj.setImageCount(0);
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoImageLibrarySaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoImageLibraryDO updateObj = new GeoImageLibraryDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setName(StrUtil.trim(updateReqVO.getName()));
        updateObj.setDescription(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getDescription())));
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
    public GeoImageLibraryRespVO getResp(Long id) {
        GeoImageLibraryDO lib = validateExists(id);
        GeoImageLibraryRespVO vo = BeanUtils.toBean(lib, GeoImageLibraryRespVO.class);
        enrichStats(Collections.singletonList(vo));
        return vo;
    }

    @Override
    public PageResult<GeoImageLibraryDO> getPage(GeoImageLibraryPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<GeoImageLibraryRespVO> getPageResp(GeoImageLibraryPageReqVO pageReqVO) {
        PageResult<GeoImageLibraryDO> pageResult = mapper.selectPage(pageReqVO);
        PageResult<GeoImageLibraryRespVO> resp = BeanUtils.toBean(pageResult, GeoImageLibraryRespVO.class);
        enrichStats(resp.getList());
        return resp;
    }

    @Override
    public GeoImageLibrarySummaryRespVO getSummary() {
        List<GeoImageLibraryDO> libraries = mapper.selectList();
        long totalLibraries = libraries.size();
        GeoImageLibrarySummaryRespVO vo = new GeoImageLibrarySummaryRespVO();
        vo.setTotalLibraries(totalLibraries);
        if (libraries.isEmpty()) {
            vo.setTotalImages(0L);
            vo.setTotalSize(0L);
            vo.setAvgImages(0.0);
            return vo;
        }
        List<Long> libIds = libraries.stream().map(GeoImageLibraryDO::getId).toList();
        List<GeoImageDO> images = imageMapper.selectListByLibraryIds(libIds);
        long totalImages = images.size();
        long totalSize = images.stream()
                .mapToLong(img -> img.getFileSize() == null ? 0L : Math.max(0L, img.getFileSize()))
                .sum();
        vo.setTotalImages(totalImages);
        vo.setTotalSize(totalSize);
        vo.setAvgImages(Math.round((totalImages * 10.0) / totalLibraries) / 10.0);
        return vo;
    }

    private void enrichStats(List<GeoImageLibraryRespVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> libIds = list.stream().map(GeoImageLibraryRespVO::getId).toList();
        List<GeoImageDO> images = imageMapper.selectListByLibraryIds(libIds);
        Map<Long, Integer> countMap = new HashMap<>();
        Map<Long, Long> sizeMap = new HashMap<>();
        Map<Long, LocalDateTime> latestMap = new HashMap<>();
        for (GeoImageDO img : images) {
            Long libId = img.getLibraryId();
            if (libId == null) {
                continue;
            }
            countMap.merge(libId, 1, Integer::sum);
            long fileSize = img.getFileSize() == null ? 0L : Math.max(0L, img.getFileSize());
            sizeMap.merge(libId, fileSize, Long::sum);
            LocalDateTime ct = img.getCreateTime();
            if (ct != null) {
                latestMap.merge(libId, ct, (a, b) -> a.isAfter(b) ? a : b);
            }
        }
        for (GeoImageLibraryRespVO vo : list) {
            vo.setImageCount(countMap.getOrDefault(vo.getId(), 0));
            vo.setTotalSize(sizeMap.getOrDefault(vo.getId(), 0L));
            vo.setLatestImageTime(latestMap.get(vo.getId()));
        }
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
