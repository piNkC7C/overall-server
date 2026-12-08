package cn.iocoder.yudao.module.geo.service.enterpriseknowledge;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgeSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ENTERPRISE_KNOWLEDGE_EMPTY;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.ENTERPRISE_KNOWLEDGE_NOT_EXISTS;

@Service
@Validated
public class GeoEnterpriseKnowledgeServiceImpl implements GeoEnterpriseKnowledgeService {

    @Resource
    private GeoEnterpriseKnowledgeMapper mapper;
    @Resource
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;

    @Override
    public Long create(GeoEnterpriseKnowledgeSaveReqVO createReqVO) {
        GeoEnterpriseKnowledgeDO obj = BeanUtils.toBean(createReqVO, GeoEnterpriseKnowledgeDO.class);
        if (obj.getStatus() == null || obj.getStatus().isEmpty()) { obj.setStatus("draft"); }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoEnterpriseKnowledgeSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoEnterpriseKnowledgeDO updateObj = BeanUtils.toBean(updateReqVO, GeoEnterpriseKnowledgeDO.class);
        if (updateObj.getStatus() == null || updateObj.getStatus().isEmpty()) { updateObj.setStatus("draft"); }
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoEnterpriseKnowledgeDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoEnterpriseKnowledgeDO> getPage(GeoEnterpriseKnowledgePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long id) {
        GeoEnterpriseKnowledgeDO project = validateExists(id);
        if (StrUtil.isBlank(project.getDraftContent())) {
            throw exception(ENTERPRISE_KNOWLEDGE_EMPTY);
        }
        GeoKnowledgeBaseDO kb = new GeoKnowledgeBaseDO();
        kb.setName(project.getName());
        kb.setDescription(StrUtil.nullToEmpty(project.getDescription()));
        kb.setContent(project.getDraftContent());
        kb.setSourceName(project.getName());
        kb.setSourceType("enterprise_knowledge");
        kb.setReviewStatus("reviewed");
        kb.setRiskLevel("low");
        kb.setCharacterCount(project.getDraftContent().length());
        kb.setWordCount(0);
        kb.setChunkCount(0);
        kb.setVectorizedChunkCount(0);
        knowledgeBaseMapper.insert(kb);
        project.setStatus("published");
        project.setPublishedKnowledgeBaseId(kb.getId());
        project.setErrorMessage("");
        mapper.updateById(project);
        return kb.getId();
    }

    private GeoEnterpriseKnowledgeDO validateExists(Long id) {
        if (id == null) {
            throw exception(ENTERPRISE_KNOWLEDGE_NOT_EXISTS);
        }
        GeoEnterpriseKnowledgeDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(ENTERPRISE_KNOWLEDGE_NOT_EXISTS);
        }
        return obj;
    }

}
