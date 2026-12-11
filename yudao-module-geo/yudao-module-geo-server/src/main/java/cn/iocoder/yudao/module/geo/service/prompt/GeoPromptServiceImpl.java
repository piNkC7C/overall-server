package cn.iocoder.yudao.module.geo.service.prompt;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.prompt.GeoPromptDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.task.GeoTaskDO;
import cn.iocoder.yudao.module.geo.dal.mysql.prompt.GeoPromptMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.task.GeoTaskMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.PROMPT_IN_USE;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.PROMPT_NOT_EXISTS;

@Service
@Validated
public class GeoPromptServiceImpl implements GeoPromptService {

    @Resource
    private GeoPromptMapper mapper;
    @Resource
    private GeoTaskMapper taskMapper;

    @Override
    public Long create(GeoPromptSaveReqVO createReqVO) {
        GeoPromptDO obj = BeanUtils.toBean(createReqVO, GeoPromptDO.class);
        obj.setName(StrUtil.trim(obj.getName()));
        obj.setDescription(StrUtil.maxLength(StrUtil.trimToEmpty(obj.getDescription()), 50));
        obj.setContent(StrUtil.trim(obj.getContent()));
        if (StrUtil.isBlank(obj.getStatus())) {
            obj.setStatus("active");
        }
        if (StrUtil.isBlank(obj.getScene())) {
            obj.setScene("task");
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public Long usePreset(GeoPromptSaveReqVO presetReqVO) {
        String name = StrUtil.trim(presetReqVO.getName());
        if (StrUtil.isNotBlank(name)) {
            GeoPromptDO existing = mapper.selectFirstByName(name);
            if (existing != null) {
                return existing.getId();
            }
        }
        return create(presetReqVO);
    }

    @Override
    public void update(GeoPromptSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoPromptDO updateObj = BeanUtils.toBean(updateReqVO, GeoPromptDO.class);
        updateObj.setName(StrUtil.trim(updateObj.getName()));
        updateObj.setDescription(StrUtil.maxLength(StrUtil.trimToEmpty(updateObj.getDescription()), 50));
        updateObj.setContent(StrUtil.trim(updateObj.getContent()));
        if (StrUtil.isBlank(updateObj.getStatus())) {
            updateObj.setStatus("active");
        }
        if (StrUtil.isBlank(updateObj.getScene())) {
            updateObj.setScene("task");
        }
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        long usageCount = taskMapper.selectCountByPromptId(id);
        if (usageCount > 0) {
            throw exception(PROMPT_IN_USE, usageCount);
        }
        mapper.deleteById(id);
    }

    @Override
    public GeoPromptDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoPromptDO> getPage(GeoPromptPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public Map<Long, Long> getTaskCountMap(Collection<Long> promptIds) {
        if (promptIds == null || promptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Long> counts = new HashMap<>();
        for (GeoTaskDO task : taskMapper.selectListByPromptIds(promptIds)) {
            if (task.getPromptId() != null) {
                counts.merge(task.getPromptId(), 1L, Long::sum);
            }
        }
        return counts;
    }

    @Override
    public Map<String, Long> getPresetTaskCountMap() {
        Map<String, Long> counts = new HashMap<>();
        for (GeoTaskDO task : taskMapper.selectListWithPresetKey()) {
            String key = StrUtil.trim(task.getPromptPresetKey());
            if (StrUtil.isNotBlank(key)) {
                counts.merge(key, 1L, Long::sum);
            }
        }
        return counts;
    }

    private GeoPromptDO validateExists(Long id) {
        if (id == null) {
            throw exception(PROMPT_NOT_EXISTS);
        }
        GeoPromptDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(PROMPT_NOT_EXISTS);
        }
        return obj;
    }

}
