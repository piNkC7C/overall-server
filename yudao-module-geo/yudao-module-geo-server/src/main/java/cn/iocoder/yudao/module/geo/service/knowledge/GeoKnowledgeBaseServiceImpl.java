package cn.iocoder.yudao.module.geo.service.knowledge;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.aimonitor.api.project.AimonitorProjectApi;
import cn.iocoder.yudao.module.aimonitor.api.project.dto.AimonitorProjectSimpleDTO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeChunkDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeChunkMapper;
import cn.iocoder.yudao.module.geo.service.knowledge.algorithm.GeoKnowledgeBaseAlgorithmClient;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportBindSupport;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class GeoKnowledgeBaseServiceImpl implements GeoKnowledgeBaseService {

    private static final int CHUNK_SIZE = 800;
    private static final int MAX_FILES = 10;

    @Resource
    private GeoKnowledgeBaseMapper mapper;
    @Resource
    private GeoKnowledgeChunkMapper chunkMapper;
    @Resource
    private GeoEnterpriseKnowledgeMapper enterpriseKnowledgeMapper;
    @Resource
    private GeoUrlImportBindSupport urlImportBindSupport;
    @Resource
    private AimonitorProjectApi aimonitorProjectApi;
    @Resource
    private GeoKnowledgeBaseAlgorithmClient algorithmClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(GeoKnowledgeBaseSaveReqVO createReqVO) {
        String name = StrUtil.trim(createReqVO.getName());
        String description = StrUtil.nullToEmpty(createReqVO.getDescription()).trim();
        String content = StrUtil.nullToEmpty(createReqVO.getContent()).trim();
        if (StrUtil.isBlank(content)) {
            throw exception(KNOWLEDGE_CONTENT_REQUIRED);
        }
        String fileType = normalizeFileType(createReqVO.getFileType());
        String importAction = normalizeImportAction(createReqVO.getImportAction());

        GeoKnowledgeBaseDO obj = new GeoKnowledgeBaseDO();
        obj.setName(name);
        obj.setDescription(description);
        obj.setContent(content);
        obj.setFileType(fileType);
        obj.setAimonitorProjectId(createReqVO.getAimonitorProjectId());
        obj.setSourceName("");
        obj.setSourceUrl("");
        obj.setSourceType("manual");
        obj.setReviewStatus("reviewed");
        obj.setRiskLevel("low");
        obj.setCharacterCount(content.length());
        obj.setWordCount(countWords(content));
        obj.setChunkCount(0);
        obj.setVectorizedChunkCount(0);
        mapper.insert(obj);

        if (!"save".equals(importAction)) {
            rebuildLocalChunks(obj);
        }
        return obj.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadCreate(String name, String description, Long aimonitorProjectId,
                             String content, String importAction, List<MultipartFile> files) {
        List<MultipartFile> validFiles = files == null ? List.of() : files.stream()
                .filter(f -> f != null && !f.isEmpty())
                .toList();
        if (validFiles.size() > MAX_FILES) {
            throw exception(KNOWLEDGE_TOO_MANY_FILES);
        }
        String trimmedContent = StrUtil.nullToEmpty(content).trim();
        if (validFiles.isEmpty() && StrUtil.isBlank(trimmedContent)) {
            throw exception(KNOWLEDGE_SOURCE_REQUIRED);
        }
        String action = normalizeImportAction(importAction);

        if (validFiles.isEmpty()) {
            GeoKnowledgeBaseSaveReqVO reqVO = new GeoKnowledgeBaseSaveReqVO();
            reqVO.setName(StrUtil.isNotBlank(name) ? name.trim() : inferNameFromContent(trimmedContent));
            reqVO.setDescription(description);
            reqVO.setContent(trimmedContent);
            reqVO.setFileType("markdown");
            reqVO.setAimonitorProjectId(aimonitorProjectId);
            reqVO.setImportAction(action);
            return create(reqVO);
        }

        // 本地解析 TXT / MD / DOCX；仅含 PDF 且算法已配置时借助算法解析正文，业务记录仍完全归我方 MySQL
        boolean hasPdf = validFiles.stream()
                .anyMatch(f -> StrUtil.endWithIgnoreCase(StrUtil.nullToEmpty(f.getOriginalFilename()), ".pdf"));
        String mergedContent;
        String resolvedFileType = "markdown";
        if (!hasPdf) {
            List<String> blocks = new ArrayList<>();
            if (StrUtil.isNotBlank(trimmedContent)) {
                blocks.add(trimmedContent);
            }
            for (MultipartFile file : validFiles) {
                String extracted = extractLocalFileText(file);
                if (StrUtil.isNotBlank(extracted)) {
                    blocks.add(validFiles.size() > 1 || StrUtil.isNotBlank(trimmedContent)
                            ? "# " + StrUtil.blankToDefault(file.getOriginalFilename(), "Document") + "\n\n" + extracted
                            : extracted);
                }
            }
            mergedContent = String.join("\n\n---\n\n", blocks).trim();
            if (validFiles.size() == 1 && StrUtil.isBlank(trimmedContent)) {
                String fn = StrUtil.nullToEmpty(validFiles.get(0).getOriginalFilename()).toLowerCase();
                if (fn.endsWith(".docx")) {
                    resolvedFileType = "word";
                } else if (fn.endsWith(".txt")) {
                    resolvedFileType = "text";
                }
            }
        } else {
            List<GeoKnowledgeBaseAlgorithmClient.UploadedBinary> binaries = new ArrayList<>(validFiles.size());
            for (MultipartFile file : validFiles) {
                try {
                    binaries.add(new GeoKnowledgeBaseAlgorithmClient.UploadedBinary(
                            StrUtil.blankToDefault(file.getOriginalFilename(), "document.pdf"),
                            StrUtil.blankToDefault(file.getContentType(), "application/octet-stream"),
                            file.getBytes()));
                } catch (IOException ex) {
                    throw exception(KNOWLEDGE_ALGORITHM_CALL_FAILED);
                }
            }
            JsonNode created = algorithmClient.upload(
                    new GeoKnowledgeBaseAlgorithmClient.UploadRequest(
                            StrUtil.trim(name), StrUtil.nullToEmpty(description).trim(),
                            trimmedContent, "save", binaries),
                    currentContext());
            JsonNode remoteKb = created.get("knowledge_base");
            mergedContent = StrUtil.blankToDefault(
                    remoteKb != null ? JsonUtils.getText(remoteKb, "content") : null, trimmedContent);
        }

        if (StrUtil.isBlank(mergedContent)) {
            throw exception(KNOWLEDGE_CONTENT_REQUIRED);
        }

        String resolvedName = StrUtil.isNotBlank(name) ? name.trim() : inferNameFromFile(validFiles.get(0));
        GeoKnowledgeBaseDO obj = new GeoKnowledgeBaseDO();
        obj.setName(resolvedName);
        obj.setDescription(StrUtil.nullToEmpty(description).trim());
        obj.setContent(mergedContent);
        obj.setFileType(resolvedFileType);
        obj.setAimonitorProjectId(aimonitorProjectId);
        obj.setSourceName(validFiles.size() == 1 ? validFiles.get(0).getOriginalFilename() : validFiles.size() + " files");
        obj.setSourceUrl("");
        obj.setSourceType("upload");
        obj.setReviewStatus("reviewed");
        obj.setRiskLevel("low");
        obj.setCharacterCount(mergedContent.length());
        obj.setWordCount(countWords(mergedContent));
        obj.setChunkCount(0);
        obj.setVectorizedChunkCount(0);
        mapper.insert(obj);

        if (!"save".equals(action)) {
            rebuildLocalChunks(obj);
        }
        return obj.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(GeoKnowledgeBaseSaveReqVO updateReqVO) {
        GeoKnowledgeBaseDO existing = validateExists(updateReqVO.getId());
        String name = StrUtil.trim(updateReqVO.getName());
        String description = StrUtil.nullToEmpty(updateReqVO.getDescription()).trim();
        String content = StrUtil.nullToEmpty(updateReqVO.getContent()).trim();
        if (StrUtil.isBlank(content)) {
            throw exception(KNOWLEDGE_CONTENT_REQUIRED);
        }
        String fileType = normalizeFileType(StrUtil.blankToDefault(updateReqVO.getFileType(), existing.getFileType()));

        int charCount = content.length();
        int wordCount = countWords(content);
        mapper.update(null, new LambdaUpdateWrapper<GeoKnowledgeBaseDO>()
                .eq(GeoKnowledgeBaseDO::getId, existing.getId())
                .set(GeoKnowledgeBaseDO::getName, name)
                .set(GeoKnowledgeBaseDO::getDescription, description)
                .set(GeoKnowledgeBaseDO::getContent, content)
                .set(GeoKnowledgeBaseDO::getFileType, fileType)
                .set(GeoKnowledgeBaseDO::getAimonitorProjectId, updateReqVO.getAimonitorProjectId())
                .set(GeoKnowledgeBaseDO::getCharacterCount, charCount)
                .set(GeoKnowledgeBaseDO::getWordCount, wordCount));

        existing.setName(name);
        existing.setDescription(description);
        existing.setContent(content);
        existing.setFileType(fileType);
        existing.setAimonitorProjectId(updateReqVO.getAimonitorProjectId());
        existing.setCharacterCount(charCount);
        existing.setWordCount(wordCount);
        rebuildLocalChunks(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        // 删库解绑：资料整理发布指针 + AI 采集 result_json.import.knowledge_base_id
        enterpriseKnowledgeMapper.clearPublishedKnowledgeBaseId(id);
        if (urlImportBindSupport != null) {
            urlImportBindSupport.clearKnowledgeBaseId(id);
        }
        chunkMapper.deleteByKnowledgeBaseId(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoKnowledgeBaseDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public GeoKnowledgeBaseRespVO getResp(Long id) {
        GeoKnowledgeBaseDO obj = validateExists(id);
        GeoKnowledgeBaseRespVO vo = toRespVO(obj);
        if (obj.getAimonitorProjectId() != null && aimonitorProjectApi != null) {
            Map<Long, AimonitorProjectSimpleDTO> map = aimonitorProjectApi.getProjectMap(
                    Collections.singleton(obj.getAimonitorProjectId()));
            vo.setAimonitorProjectName(resolveProjectName(map.get(obj.getAimonitorProjectId())));
        }
        return vo;
    }

    @Override
    public GeoKnowledgeBaseDetailRespVO getDetail(Long id) {
        GeoKnowledgeBaseDO obj = validateExists(id);
        List<GeoKnowledgeChunkDO> chunks = chunkMapper.selectListByKnowledgeBaseId(id);
        if (chunks.isEmpty() && obj.getAlgorithmKnowledgeBaseId() != null && obj.getAlgorithmKnowledgeBaseId() > 0
                && algorithmClient != null && algorithmClient.isConfigured()) {
            syncChunksFromRemoteBestEffort(obj, currentContext());
            obj = mapper.selectById(id);
            chunks = chunkMapper.selectListByKnowledgeBaseId(id);
        }
        GeoKnowledgeBaseDetailRespVO detail = new GeoKnowledgeBaseDetailRespVO();
        detail.setKnowledgeBase(getResp(obj.getId()));
        detail.setChunks(chunks.stream().map(this::toChunkRespVO).toList());
        return detail;
    }

    @Override
    public PageResult<GeoKnowledgeBaseDO> getPage(GeoKnowledgeBasePageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<GeoKnowledgeBaseRespVO> getRespPage(GeoKnowledgeBasePageReqVO pageReqVO) {
        PageResult<GeoKnowledgeBaseDO> page = mapper.selectPage(pageReqVO);
        List<GeoKnowledgeBaseDO> rows = page.getList();
        if (CollUtil.isEmpty(rows)) {
            return new PageResult<>(Collections.emptyList(), page.getTotal());
        }
        Set<Long> projectIds = rows.stream()
                .map(GeoKnowledgeBaseDO::getAimonitorProjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, AimonitorProjectSimpleDTO> projectMap = (CollUtil.isEmpty(projectIds) || aimonitorProjectApi == null)
                ? Collections.emptyMap()
                : aimonitorProjectApi.getProjectMap(projectIds);
        List<GeoKnowledgeBaseRespVO> list = rows.stream().map(row -> {
            GeoKnowledgeBaseRespVO vo = toRespVO(row);
            if (row.getAimonitorProjectId() != null) {
                vo.setAimonitorProjectName(resolveProjectName(projectMap.get(row.getAimonitorProjectId())));
            }
            return vo;
        }).toList();
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public GeoKnowledgeBaseSummaryRespVO getSummary(Long aimonitorProjectId, String name) {
        List<GeoKnowledgeBaseDO> rows = mapper.selectListForSummary(aimonitorProjectId, name);
        long totalKnowledge = rows.size();
        long totalWords = 0;
        long totalChunks = 0;
        long totalVectorized = 0;
        for (GeoKnowledgeBaseDO row : rows) {
            totalWords += safeInt(row.getWordCount());
            int c = safeInt(row.getChunkCount());
            int v = Math.min(c, safeInt(row.getVectorizedChunkCount()));
            totalChunks += c;
            totalVectorized += v;
        }
        GeoKnowledgeBaseSummaryRespVO vo = new GeoKnowledgeBaseSummaryRespVO();
        vo.setTotalKnowledge(totalKnowledge);
        vo.setTotalWords(totalWords);
        vo.setTotalChunks(totalChunks);
        vo.setPendingVectors(Math.max(0L, totalChunks - totalVectorized));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoKnowledgeBaseRefreshRespVO refreshChunks(Long id) {
        GeoKnowledgeBaseDO kb = validateExists(id);
        if (StrUtil.isBlank(kb.getContent())) {
            throw exception(KNOWLEDGE_CONTENT_REQUIRED);
        }

        if (algorithmClient != null && algorithmClient.isConfigured()) {
            GeoKnowledgeBaseAlgorithmClient.AlgorithmContext ctx = currentContext();
            Long algoId = ensureRemoteBound(kb, ctx);
            JsonNode refreshed = algorithmClient.refreshChunks(algoId, ctx);
            syncChunksFromRemoteBestEffort(kb, ctx);

            GeoKnowledgeBaseDO latest = mapper.selectById(id);
            GeoKnowledgeBaseRefreshRespVO resp = new GeoKnowledgeBaseRefreshRespVO();
            resp.setChunkCount(refreshed.hasNonNull("chunk_count")
                    ? refreshed.get("chunk_count").asInt()
                    : safeInt(latest != null ? latest.getChunkCount() : kb.getChunkCount()));
            resp.setVectorizedCount(refreshed.hasNonNull("vectorized_count")
                    ? refreshed.get("vectorized_count").asInt()
                    : safeInt(latest != null ? latest.getVectorizedChunkCount() : kb.getVectorizedChunkCount()));
            resp.setEmbeddingProvider(StrUtil.nullToEmpty(JsonUtils.getText(refreshed, "embedding_provider")));
            resp.setEmbeddingModel(StrUtil.nullToEmpty(JsonUtils.getText(refreshed, "embedding_model")));
            return resp;
        }

        int count = rebuildLocalChunks(kb);
        GeoKnowledgeBaseRefreshRespVO resp = new GeoKnowledgeBaseRefreshRespVO();
        resp.setChunkCount(count);
        resp.setVectorizedCount(0);
        resp.setEmbeddingProvider("");
        resp.setEmbeddingModel("");
        return resp;
    }

    @Override
    public GeoKnowledgeBaseRetrieveRespVO retrieve(GeoKnowledgeBaseRetrieveReqVO reqVO) {
        GeoKnowledgeBaseDO kb = validateExists(reqVO.getId());
        String query = StrUtil.trim(reqVO.getQuery());
        if (StrUtil.isBlank(query)) {
            throw exception(KNOWLEDGE_QUERY_REQUIRED);
        }
        int topK = reqVO.getTopK() != null ? Math.max(1, Math.min(20, reqVO.getTopK())) : 5;

        GeoKnowledgeBaseAlgorithmClient.AlgorithmContext ctx = currentContext();
        Long algoId = ensureRemoteBound(kb, ctx);
        JsonNode res = algorithmClient.retrieve(algoId, query, topK, ctx);

        List<GeoKnowledgeBaseRetrieveRespVO.Hit> hits = new ArrayList<>();
        JsonNode hitsNode = res != null ? res.get("hits") : null;
        if (hitsNode != null && hitsNode.isArray()) {
            for (JsonNode node : hitsNode) {
                GeoKnowledgeBaseRetrieveRespVO.Hit hit = new GeoKnowledgeBaseRetrieveRespVO.Hit();
                if (node.hasNonNull("chunk_id")) {
                    hit.setChunkId(node.get("chunk_id").asLong());
                }
                hit.setChunkTitle(StrUtil.nullToEmpty(JsonUtils.getText(node, "chunk_title")));
                hit.setContent(StrUtil.nullToEmpty(JsonUtils.getText(node, "content")));
                hit.setScore(node.hasNonNull("score") ? node.get("score").asDouble() : 0.0);
                hits.add(hit);
            }
        }
        GeoKnowledgeBaseRetrieveRespVO resp = new GeoKnowledgeBaseRetrieveRespVO();
        resp.setHits(hits);
        return resp;
    }

    @Override
    public List<GeoProjectOptionRespVO> getProjectOptions(String keyword) {
        if (aimonitorProjectApi == null) {
            return Collections.emptyList();
        }
        List<AimonitorProjectSimpleDTO> projects = aimonitorProjectApi.searchUserProjects(getLoginUserId(), keyword, 20);
        if (CollUtil.isEmpty(projects)) {
            return Collections.emptyList();
        }
        return projects.stream().map(p -> {
            GeoProjectOptionRespVO opt = new GeoProjectOptionRespVO();
            opt.setId(p.getId());
            opt.setName(resolveProjectName(p));
            opt.setBrandName(p.getBrandName());
            return opt;
        }).toList();
    }

    private Long ensureRemoteBound(GeoKnowledgeBaseDO kb, GeoKnowledgeBaseAlgorithmClient.AlgorithmContext ctx) {
        if (kb.getAlgorithmKnowledgeBaseId() != null && kb.getAlgorithmKnowledgeBaseId() > 0) {
            return kb.getAlgorithmKnowledgeBaseId();
        }
        if (StrUtil.isBlank(kb.getContent())) {
            throw exception(KNOWLEDGE_CONTENT_REQUIRED);
        }
        JsonNode created = algorithmClient.create(
                new GeoKnowledgeBaseAlgorithmClient.CreateRequest(
                        kb.getName(),
                        StrUtil.nullToEmpty(kb.getDescription()),
                        kb.getContent(),
                        normalizeFileType(kb.getFileType()),
                        "save_and_chunk"),
                ctx);
        JsonNode remoteKb = created.get("knowledge_base");
        Long algoId = remoteKb != null && remoteKb.hasNonNull("id") ? remoteKb.get("id").asLong() : null;
        if (algoId == null || algoId <= 0) {
            throw exception(KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
        kb.setAlgorithmKnowledgeBaseId(algoId);
        mapper.update(null, new LambdaUpdateWrapper<GeoKnowledgeBaseDO>()
                .eq(GeoKnowledgeBaseDO::getId, kb.getId())
                .set(GeoKnowledgeBaseDO::getAlgorithmKnowledgeBaseId, algoId));
        return algoId;
    }

    private void syncChunksFromRemoteBestEffort(GeoKnowledgeBaseDO kb, GeoKnowledgeBaseAlgorithmClient.AlgorithmContext ctx) {
        if (kb.getAlgorithmKnowledgeBaseId() == null || kb.getAlgorithmKnowledgeBaseId() <= 0) {
            return;
        }
        try {
            JsonNode detail = algorithmClient.getDetail(kb.getAlgorithmKnowledgeBaseId(), ctx);
            if (detail == null) {
                return;
            }
            JsonNode remoteKb = detail.get("knowledge_base");
            if (remoteKb != null) {
                applyRemoteMeta(kb, remoteKb);
            }
            JsonNode chunksNode = detail.get("chunks_preview");
            if (chunksNode != null && chunksNode.isArray()) {
                chunkMapper.deleteByKnowledgeBaseId(kb.getId());
                int idx = 0;
                int vectorized = 0;
                for (JsonNode node : chunksNode) {
                    GeoKnowledgeChunkDO chunk = new GeoKnowledgeChunkDO();
                    chunk.setKnowledgeBaseId(kb.getId());
                    chunk.setChunkIndex(node.hasNonNull("chunk_index") ? node.get("chunk_index").asInt() : idx);
                    chunk.setChunkTitle(StrUtil.maxLength(StrUtil.nullToEmpty(JsonUtils.getText(node, "chunk_title")), 250));
                    chunk.setSectionPath(StrUtil.maxLength(StrUtil.nullToEmpty(JsonUtils.getText(node, "section_path")), 500));
                    chunk.setChunkStrategy(StrUtil.blankToDefault(JsonUtils.getText(node, "chunk_strategy"), "structured_rule"));
                    String chunkContent = StrUtil.nullToEmpty(JsonUtils.getText(node, "content"));
                    chunk.setContent(chunkContent);
                    int dims = node.hasNonNull("embedding_dimensions") ? node.get("embedding_dimensions").asInt() : 0;
                    chunk.setEmbeddingDimensions(Math.max(0, dims));
                    if (dims > 0) {
                        vectorized++;
                    }
                    int tokens = node.hasNonNull("token_count")
                            ? node.get("token_count").asInt()
                            : estimateTokens(chunkContent);
                    chunk.setTokenCount(Math.max(0, tokens));
                    chunkMapper.insert(chunk);
                    idx++;
                }
                kb.setChunkCount(idx);
                kb.setVectorizedChunkCount(vectorized);
                mapper.updateById(kb);
            }
        } catch (Exception ex) {
            log.warn("[GeoKnowledgeBaseService][syncChunksFromRemote] failed id={} algoId={} err={}",
                    kb.getId(), kb.getAlgorithmKnowledgeBaseId(), ex.getMessage());
        }
    }

    private int rebuildLocalChunks(GeoKnowledgeBaseDO kb) {
        chunkMapper.deleteByKnowledgeBaseId(kb.getId());
        List<String> parts = splitContent(StrUtil.nullToEmpty(kb.getContent()));
        int index = 0;
        for (String part : parts) {
            GeoKnowledgeChunkDO chunk = new GeoKnowledgeChunkDO();
            chunk.setKnowledgeBaseId(kb.getId());
            chunk.setChunkIndex(index++);
            chunk.setChunkTitle("");
            chunk.setSectionPath("");
            chunk.setChunkStrategy("structured_rule");
            chunk.setTokenCount(estimateTokens(part));
            chunk.setContent(part);
            chunk.setEmbeddingDimensions(0);
            chunkMapper.insert(chunk);
        }
        kb.setChunkCount(parts.size());
        kb.setVectorizedChunkCount(0);
        mapper.updateById(kb);
        return parts.size();
    }

    private void applyRemoteMeta(GeoKnowledgeBaseDO kb, JsonNode remoteKb) {
        String remoteContent = JsonUtils.getText(remoteKb, "content");
        if (StrUtil.isNotBlank(remoteContent)) {
            kb.setContent(remoteContent);
        }
        String remoteType = JsonUtils.getText(remoteKb, "file_type");
        if (StrUtil.isNotBlank(remoteType)) {
            kb.setFileType(normalizeFileType(remoteType));
        }
        if (remoteKb.hasNonNull("character_count")) {
            kb.setCharacterCount(remoteKb.get("character_count").asInt());
        }
        if (remoteKb.hasNonNull("word_count")) {
            kb.setWordCount(remoteKb.get("word_count").asInt());
        }
    }

    private GeoKnowledgeBaseRespVO toRespVO(GeoKnowledgeBaseDO obj) {
        GeoKnowledgeBaseRespVO vo = BeanUtils.toBean(obj, GeoKnowledgeBaseRespVO.class);
        vo.setFileType(normalizeFileType(obj.getFileType()));
        return vo;
    }

    private GeoKnowledgeChunkRespVO toChunkRespVO(GeoKnowledgeChunkDO chunk) {
        GeoKnowledgeChunkRespVO vo = new GeoKnowledgeChunkRespVO();
        vo.setId(chunk.getId());
        vo.setChunkIndex(safeInt(chunk.getChunkIndex()));
        vo.setChunkTitle(StrUtil.nullToEmpty(chunk.getChunkTitle()));
        vo.setSectionPath(StrUtil.nullToEmpty(chunk.getSectionPath()));
        vo.setChunkStrategy(StrUtil.blankToDefault(chunk.getChunkStrategy(), "structured_rule"));
        String content = StrUtil.nullToEmpty(chunk.getContent());
        vo.setContent(content);
        vo.setContentLength(content.length());
        int tokens = safeInt(chunk.getTokenCount());
        vo.setTokenCount(tokens > 0 ? tokens : estimateTokens(content));
        int dims = safeInt(chunk.getEmbeddingDimensions());
        vo.setEmbeddingDimensions(dims);
        vo.setVectorized(dims > 0);
        return vo;
    }

    private GeoKnowledgeBaseAlgorithmClient.AlgorithmContext currentContext() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String lang = AlgorithmHttpClient.isChineseLocale() ? "zh-CN" : "en-US";
        return new GeoKnowledgeBaseAlgorithmClient.AlgorithmContext(
                tenantId != null && tenantId >= 1 ? tenantId : 1L,
                userId != null && userId >= 1 ? userId : 1L,
                "admin",
                lang);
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

    private static int countWords(String content) {
        if (StrUtil.isBlank(content)) {
            return 0;
        }
        String plain = content.replaceAll("<[^>]+>", "").trim();
        return plain.length();
    }

    private static int estimateTokens(String content) {
        if (StrUtil.isBlank(content)) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(content.length() / 2.5));
    }

    private static String normalizeFileType(String fileType) {
        if ("word".equalsIgnoreCase(fileType)) {
            return "word";
        }
        if ("text".equalsIgnoreCase(fileType)) {
            return "text";
        }
        return "markdown";
    }

    private static String normalizeImportAction(String importAction) {
        return "save".equalsIgnoreCase(importAction) ? "save" : "save_and_chunk";
    }

    private static String inferNameFromFile(MultipartFile file) {
        String filename = StrUtil.nullToEmpty(file.getOriginalFilename()).trim();
        int dot = filename.lastIndexOf('.');
        String base = dot > 0 ? filename.substring(0, dot) : filename;
        return StrUtil.blankToDefault(base.trim(), "Untitled Knowledge Base");
    }

    /** 本地解析 TXT / MD / DOCX 文本内容（不依赖外部算法服务） */
    private static String extractLocalFileText(MultipartFile file) {
        String filename = StrUtil.nullToEmpty(file.getOriginalFilename()).toLowerCase();
        try {
            byte[] bytes = file.getBytes();
            if (filename.endsWith(".docx")) {
                return extractDocxText(bytes);
            }
            return new String(bytes, java.nio.charset.StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        } catch (Exception ex) {
            log.warn("[GeoKnowledgeBaseService][extractLocalFileText] parse failed name={} err={}",
                    filename, ex.getMessage());
            return "";
        }
    }

    private static String extractDocxText(byte[] bytes) throws Exception {
        try (java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(bytes))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
                    dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                    dbf.setNamespaceAware(true);
                    org.w3c.dom.Document doc = dbf.newDocumentBuilder().parse(zis);
                    org.w3c.dom.NodeList nodes = doc.getElementsByTagNameNS("*", "t");
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < nodes.getLength(); i++) {
                        String text = StrUtil.trim(nodes.item(i).getTextContent());
                        if (StrUtil.isNotEmpty(text)) {
                            if (sb.length() > 0) {
                                sb.append('\n');
                            }
                            sb.append(text);
                        }
                    }
                    return sb.toString().trim();
                }
            }
        }
        return "";
    }

    private static String inferNameFromContent(String content) {
        for (String line : content.split("\\R")) {
            String candidate = line.replaceFirst("^#{1,6}\\s*", "").trim();
            if (StrUtil.isNotBlank(candidate)) {
                return StrUtil.maxLength(candidate, 60);
            }
        }
        return "Untitled Knowledge Base";
    }

    private static String resolveProjectName(AimonitorProjectSimpleDTO dto) {
        if (dto == null) {
            return "";
        }
        return StrUtil.blankToDefault(dto.getName(), StrUtil.nullToEmpty(dto.getBrandName()));
    }

    private static int safeInt(Integer value) {
        return value == null ? 0 : value;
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
