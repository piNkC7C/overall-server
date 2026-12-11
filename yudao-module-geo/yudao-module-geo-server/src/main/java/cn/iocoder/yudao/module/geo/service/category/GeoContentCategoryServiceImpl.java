package cn.iocoder.yudao.module.geo.service.category;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.category.vo.GeoContentCategorySaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.category.GeoContentCategoryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.category.GeoContentCategoryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Locale;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.CONTENT_CATEGORY_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.CONTENT_CATEGORY_NOT_EXISTS;

/**
 * GEO 内容分类 Service 实现类（租户共享）。
 */
@Service
@Validated
public class GeoContentCategoryServiceImpl implements GeoContentCategoryService {

    @Resource
    private GeoContentCategoryMapper categoryMapper;

    @Override
    public Long create(GeoContentCategorySaveReqVO createReqVO) {
        String name = StrUtil.trim(createReqVO.getName());
        validateNameUnique(null, name);
        GeoContentCategoryDO obj = BeanUtils.toBean(createReqVO, GeoContentCategoryDO.class);
        obj.setName(name);
        obj.setSlug(normalizeSlug(createReqVO.getSlug(), name));
        obj.setDescription(StrUtil.nullToEmpty(StrUtil.trim(createReqVO.getDescription())));
        obj.setSortOrder(createReqVO.getSortOrder() == null ? 0 : createReqVO.getSortOrder());
        categoryMapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoContentCategorySaveReqVO updateReqVO) {
        GeoContentCategoryDO existing = validateExists(updateReqVO.getId());
        String name = StrUtil.trim(updateReqVO.getName());
        validateNameUnique(existing.getId(), name);
        GeoContentCategoryDO updateObj = BeanUtils.toBean(updateReqVO, GeoContentCategoryDO.class);
        updateObj.setName(name);
        updateObj.setSlug(normalizeSlug(updateReqVO.getSlug(), name));
        updateObj.setDescription(StrUtil.nullToEmpty(StrUtil.trim(updateReqVO.getDescription())));
        updateObj.setSortOrder(updateReqVO.getSortOrder() == null ? existing.getSortOrder() : updateReqVO.getSortOrder());
        categoryMapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        categoryMapper.deleteById(id);
    }

    @Override
    public GeoContentCategoryDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public List<GeoContentCategoryDO> getList() {
        return categoryMapper.selectListOrdered();
    }

    private GeoContentCategoryDO validateExists(Long id) {
        if (id == null) {
            throw exception(CONTENT_CATEGORY_NOT_EXISTS);
        }
        GeoContentCategoryDO obj = categoryMapper.selectById(id);
        if (obj == null) {
            throw exception(CONTENT_CATEGORY_NOT_EXISTS);
        }
        return obj;
    }

    private void validateNameUnique(Long id, String name) {
        GeoContentCategoryDO dup = categoryMapper.selectByName(name);
        if (dup != null && !dup.getId().equals(id)) {
            throw exception(CONTENT_CATEGORY_NAME_DUPLICATE);
        }
    }

    private static String normalizeSlug(String slug, String name) {
        String raw = StrUtil.isNotBlank(slug) ? slug.trim() : name;
        String normalized = raw.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-+|-+$", "");
        return StrUtil.maxLength(StrUtil.blankToDefault(normalized, "category"), 160);
    }

}
