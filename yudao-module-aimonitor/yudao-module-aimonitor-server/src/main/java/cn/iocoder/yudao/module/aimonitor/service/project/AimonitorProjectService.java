package cn.iocoder.yudao.module.aimonitor.service.project;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectCreateReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectPageReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorProjectUpdateReqVO;
import cn.iocoder.yudao.module.aimonitor.controller.admin.project.vo.AimonitorPreflightReqVO;
import cn.iocoder.yudao.module.aimonitor.dal.dataobject.project.AimonitorProjectDO;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

public interface AimonitorProjectService {

    Long createProject(AimonitorProjectCreateReqVO createReqVO);

    void updateProject(AimonitorProjectUpdateReqVO updateReqVO);

    void deleteProject(Long id);

    AimonitorProjectDO getProject(Long id);

    PageResult<AimonitorProjectDO> getProjectPage(AimonitorProjectPageReqVO pageReqVO);

    /** 本地 creator ∩ 算法 summary，项目 id 换成本地 id */
    List<Object> getProjectSummary(Integer limit);

    JsonNode preflight(AimonitorPreflightReqVO reqVO);

    JsonNode getOverview(Long id);

    JsonNode listScans(Long id, Integer limit);

    JsonNode createScan(Long id, Map<String, Object> body);

    JsonNode getScan(Long id, String scanId);

    JsonNode getReport(Long id, String scanId);

    JsonNode getSchedule(Long id);

    JsonNode putSchedule(Long id, Map<String, Object> body);

    JsonNode listPanels(Long id);

    JsonNode generateQuestions(Long id, Map<String, Object> body);

    JsonNode saveActivePanel(Long id, Map<String, Object> body);

    JsonNode refreshFacts(Long id);

}
