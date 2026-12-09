package cn.iocoder.yudao.module.geo.service.knowledge;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBasePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeChunkDO;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeChunkMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KNOWLEDGE_NOT_EXISTS;

@Service
@Validated
public class GeoKnowledgeBaseServiceImpl implements GeoKnowledgeBaseService {

    private static final int CHUNK_SIZE = 800;

    @Resource
    private GeoKnowledgeBaseMapper mapper;
    @Resource
    private GeoKnowledgeChunkMapper chunkMapper;

    @Override
    public Long create(GeoKnowledgeBaseSaveReqVO createReqVO) {
        GeoKnowledgeBaseDO obj = BeanUtils.toBean(createReqVO, GeoKnowledgeBaseDO.class);
        if (obj.getReviewStatus() == null || obj.getReviewStatus().isEmpty()) { obj.setReviewStatus("draft"); }
        if (obj.getRiskLevel() == null || obj.getRiskLevel().isEmpty()) { obj.setRiskLevel("low"); }
        if (obj.getContent() != null) { obj.setCharacterCount(obj.getContent().length()); obj.setWordCount(obj.getContent().trim().isEmpty()?0:obj.getContent().trim().split("\\s+").length); }
        if (obj.getChunkCount() == null) { obj.setChunkCount(0); }
        if (obj.getVectorizedChunkCount() == null) { obj.setVectorizedChunkCount(0); }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoKnowledgeBaseSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoKnowledgeBaseDO updateObj = BeanUtils.toBean(updateReqVO, GeoKnowledgeBaseDO.class);
        if (updateObj.getReviewStatus() == null || updateObj.getReviewStatus().isEmpty()) { updateObj.setReviewStatus("draft"); }
        if (updateObj.getRiskLevel() == null || updateObj.getRiskLevel().isEmpty()) { updateObj.setRiskLevel("low"); }
        if (updateObj.getContent() != null) { updateObj.setCharacterCount(updateObj.getContent().length()); updateObj.setWordCount(updateObj.getContent().trim().isEmpty()?0:updateObj.getContent().trim().split("\\s+").length); }
        if (updateObj.getChunkCount() == null) { updateObj.setChunkCount(0); }
        if (updateObj.getVectorizedChunkCount() == null) { updateObj.setVectorizedChunkCount(0); }
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoKnowledgeBaseDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoKnowledgeBaseDO> getPage(GeoKnowledgeBasePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshChunks(Long id) {
        GeoKnowledgeBaseDO kb = validateExists(id);
        chunkMapper.deleteByKnowledgeBaseId(id);
        List<String> parts = splitContent(StrUtil.nullToEmpty(kb.getContent()));
        int index = 0;
        for (String part : parts) {
            GeoKnowledgeChunkDO chunk = new GeoKnowledgeChunkDO();
            chunk.setKnowledgeBaseId(id);
            chunk.setChunkIndex(index++);
            chunk.setContent(part);
            chunk.setEmbeddingDimensions(0);
            chunkMapper.insert(chunk);
        }
        kb.setChunkCount(parts.size());
        kb.setVectorizedChunkCount(0);
        mapper.updateById(kb);
    }

    private static List<String> splitContent(String content) {
        List<String> parts = new ArrayList<>();
        String normalized = content.replace("\r\n", "\n").trim();
        if (normalized.isEmpty()) {
            return parts;
        }
        String[] paragraphs = normalized.split("\\n{2,}");
        StringBuilder buf = new StringBuilder();
        for (String paragraph : paragraphs) {
            String p = paragraph.trim();
            if (p.isEmpty()) {
                continue;
            }
            if (buf.length() + p.length() + 1 > CHUNK_SIZE && buf.length() > 0) {
                parts.add(buf.toString());
                buf.setLength(0);
            }
            if (buf.length() > 0) {
                buf.append('\n');
            }
            buf.append(p);
            if (buf.length() >= CHUNK_SIZE) {
                parts.add(buf.toString());
                buf.setLength(0);
            }
        }
        if (buf.length() > 0) {
            parts.add(buf.toString());
        }
        return parts;
    }

    private GeoKnowledgeBaseDO validateExists(Long id) {
        if (id == null) {
            throw exception(KNOWLEDGE_NOT_EXISTS);
        }
        GeoKnowledgeBaseDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(KNOWLEDGE_NOT_EXISTS);
        }
        return obj;
    }

}
