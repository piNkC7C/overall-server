package cn.iocoder.yudao.module.aimonitor.api.project;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.iocoder.yudao.module.aimonitor.api.project.dto.AimonitorProjectSimpleDTO;
import cn.iocoder.yudao.module.aimonitor.dal.dataobject.project.AimonitorProjectDO;
import cn.iocoder.yudao.module.aimonitor.dal.mysql.project.AimonitorProjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * AI 监测项目跨模块 API 实现
 */
@Service
public class AimonitorProjectApiImpl implements AimonitorProjectApi {

    @Resource
    private AimonitorProjectMapper projectMapper;

    @Override
    public Map<Long, AimonitorProjectSimpleDTO> getProjectMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<AimonitorProjectDO> list = projectMapper.selectByIds(ids);
        return CollectionUtils.convertMap(
                BeanUtils.toBean(list, AimonitorProjectSimpleDTO.class),
                AimonitorProjectSimpleDTO::getId
        );
    }

    @Override
    public List<AimonitorProjectSimpleDTO> searchUserProjects(Long userId, String keyword, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }
        int safeLimit = Math.max(1, Math.min(limit, 50));
        LambdaQueryWrapper<AimonitorProjectDO> wrapper = new LambdaQueryWrapperX<AimonitorProjectDO>()
                .eq(AimonitorProjectDO::getCreator, String.valueOf(userId))
                .ne(AimonitorProjectDO::getStatus, "archived")
                .orderByDesc(AimonitorProjectDO::getId);
        String trimmed = StrUtil.trim(keyword);
        if (StrUtil.isNotEmpty(trimmed)) {
            wrapper.and(w -> w.like(AimonitorProjectDO::getName, trimmed)
                    .or()
                    .like(AimonitorProjectDO::getBrandName, trimmed));
        }
        wrapper.last("LIMIT " + safeLimit);
        List<AimonitorProjectDO> list = projectMapper.selectList(wrapper);
        return BeanUtils.toBean(list, AimonitorProjectSimpleDTO.class);
    }

}
