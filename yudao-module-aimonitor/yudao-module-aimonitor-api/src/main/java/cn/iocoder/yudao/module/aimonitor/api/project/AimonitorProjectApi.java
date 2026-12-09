package cn.iocoder.yudao.module.aimonitor.api.project;

import cn.iocoder.yudao.module.aimonitor.api.project.dto.AimonitorProjectSimpleDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * AI 监测项目跨模块 API
 */
public interface AimonitorProjectApi {

    /**
     * 按编号批量查询当前租户下的监测项目（用于租户共享资源展示已绑定项目名）
     */
    Map<Long, AimonitorProjectSimpleDTO> getProjectMap(Collection<Long> ids);

    /**
     * 按当前用户（creator）远程搜索可选监测项目
     */
    List<AimonitorProjectSimpleDTO> searchUserProjects(Long userId, String keyword, int limit);

}
