package cn.iocoder.yudao.module.geo.service.material;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.material.vo.GeoMaterialSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.image.GeoImageDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.mysql.aimodel.GeoAiModelMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.image.GeoImageMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeChunkMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.prompt.GeoPromptMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class GeoMaterialServiceImpl implements GeoMaterialService {

    @Resource private GeoEnterpriseKnowledgeMapper enterpriseKnowledgeMapper;
    @Resource private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource private GeoKnowledgeChunkMapper knowledgeChunkMapper;
    @Resource private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource private GeoKeywordMapper keywordMapper;
    @Resource private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource private GeoTitleMapper titleMapper;
    @Resource private GeoImageLibraryMapper imageLibraryMapper;
    @Resource private GeoImageMapper imageMapper;
    @Resource private GeoAuthorMapper authorMapper;
    @Resource private GeoAiModelMapper aiModelMapper;
    @Resource private GeoPromptMapper promptMapper;

    @Override
    public GeoMaterialSummaryRespVO getSummary() {
        GeoMaterialSummaryRespVO vo = new GeoMaterialSummaryRespVO();
        long knowledge = knowledgeBaseMapper.selectCount();
        long chunks = knowledgeChunkMapper.selectCount();
        long vectorized = knowledgeChunkMapper.selectVectorizedCount();
        long embeddingModels = aiModelMapper.selectCount(new LambdaQueryWrapperX<GeoAiModelDO>()
                .eq(GeoAiModelDO::getStatus, "active")
                .eq(GeoAiModelDO::getModelType, "embedding"));
        vo.setEnterprise(enterpriseKnowledgeMapper.selectCount());
        vo.setKnowledge(knowledge);
        vo.setKeywordLibraries(keywordLibraryMapper.selectCount());
        // Count only items whose library still exists; soft-delete orphans from older non-cascade deletes.
        // Use tenant-scoped id lists (not raw notInSql) so cross-tenant id reuse cannot hide orphans.
        List<Long> keywordLibIds = keywordLibraryMapper.selectList().stream()
                .map(lib -> lib.getId()).toList();
        if (keywordLibIds.isEmpty()) {
            keywordMapper.delete(new LambdaQueryWrapperX<GeoKeywordDO>().isNotNull(GeoKeywordDO::getId));
            vo.setKeywords(0L);
        } else {
            keywordMapper.delete(new LambdaQueryWrapperX<GeoKeywordDO>()
                    .notIn(GeoKeywordDO::getLibraryId, keywordLibIds));
            vo.setKeywords(keywordMapper.selectCount(new LambdaQueryWrapperX<GeoKeywordDO>()
                    .in(GeoKeywordDO::getLibraryId, keywordLibIds)));
        }
        vo.setTitleLibraries(titleLibraryMapper.selectCount());
        List<Long> titleLibIds = titleLibraryMapper.selectList().stream()
                .map(lib -> lib.getId()).toList();
        if (titleLibIds.isEmpty()) {
            titleMapper.delete(new LambdaQueryWrapperX<GeoTitleDO>().isNotNull(GeoTitleDO::getId));
            vo.setTitles(0L);
        } else {
            titleMapper.delete(new LambdaQueryWrapperX<GeoTitleDO>()
                    .notIn(GeoTitleDO::getLibraryId, titleLibIds));
            vo.setTitles(titleMapper.selectCount(new LambdaQueryWrapperX<GeoTitleDO>()
                    .in(GeoTitleDO::getLibraryId, titleLibIds)));
        }
        vo.setImageLibraries(imageLibraryMapper.selectCount());
        List<Long> imageLibIds = imageLibraryMapper.selectList().stream()
                .map(lib -> lib.getId()).toList();
        if (imageLibIds.isEmpty()) {
            imageMapper.delete(new LambdaQueryWrapperX<GeoImageDO>().isNotNull(GeoImageDO::getId));
            vo.setImages(0L);
        } else {
            imageMapper.delete(new LambdaQueryWrapperX<GeoImageDO>()
                    .notIn(GeoImageDO::getLibraryId, imageLibIds));
            vo.setImages(imageMapper.selectCount(new LambdaQueryWrapperX<GeoImageDO>()
                    .in(GeoImageDO::getLibraryId, imageLibIds)));
        }
        vo.setAuthors(authorMapper.selectCount());
        vo.setAiModels(aiModelMapper.selectCount());
        vo.setPrompts(promptMapper.selectCount());
        vo.setKnowledgeChunks(chunks);
        vo.setVectorizedChunks(vectorized);
        vo.setUnvectorizedChunks(Math.max(0, chunks - vectorized));
        vo.setActiveEmbeddingModels(embeddingModels);
        List<GeoAiModelDO> emb = aiModelMapper.selectList(new LambdaQueryWrapperX<GeoAiModelDO>()
                .eq(GeoAiModelDO::getStatus, "active")
                .eq(GeoAiModelDO::getModelType, "embedding")
                .orderByAsc(GeoAiModelDO::getFailoverPriority)
                .last("LIMIT 1"));
        vo.setDefaultEmbeddingModel(emb.isEmpty() ? "" : emb.get(0).getName());
        vo.setChunkStrategy("rule");
        List<GeoKnowledgeBaseDO> latest = knowledgeBaseMapper.selectList(new LambdaQueryWrapperX<GeoKnowledgeBaseDO>()
                .orderByDesc(GeoKnowledgeBaseDO::getUpdateTime)
                .last("LIMIT 1"));
        vo.setLatestKnowledgeUpdatedAt(latest.isEmpty() || latest.get(0).getUpdateTime() == null
                ? ""
                : latest.get(0).getUpdateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        long reviewed = knowledgeBaseMapper.selectCount(new LambdaQueryWrapperX<GeoKnowledgeBaseDO>()
                .in(GeoKnowledgeBaseDO::getReviewStatus, "reviewed", "approved", "verified"));
        vo.setReviewedKnowledgeBases(reviewed);
        long metadataReady = knowledgeBaseMapper.selectCount(new LambdaQueryWrapperX<GeoKnowledgeBaseDO>()
                .ne(GeoKnowledgeBaseDO::getSourceName, "")
                .isNotNull(GeoKnowledgeBaseDO::getSourceName));
        vo.setMetadataReadyCount(metadataReady);
        long highRiskPending = knowledgeBaseMapper.selectCount(new LambdaQueryWrapperX<GeoKnowledgeBaseDO>()
                .eq(GeoKnowledgeBaseDO::getRiskLevel, "high")
                .notIn(GeoKnowledgeBaseDO::getReviewStatus, "reviewed", "approved", "verified"));
        vo.setHighRiskPendingCount(highRiskPending);
        vo.setKnowledgeQuotaUsed(knowledge);
        // Align fz materials hub display (used / plan limit); Standard plan shows 20.
        vo.setKnowledgeQuotaLimit(20L);
        if (knowledge <= 0) {
            vo.setKnowledgeHealth("empty");
        } else if (embeddingModels <= 0) {
            vo.setKnowledgeHealth("no_embedding");
        } else if (chunks - vectorized > 0) {
            vo.setKnowledgeHealth("needs_vectorization");
        } else {
            vo.setKnowledgeHealth("ready");
        }
        return vo;
    }

}
