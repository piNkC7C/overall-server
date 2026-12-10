package cn.iocoder.yudao.module.geo.service.enterpriseknowledge;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.algorithm.core.AlgorithmHttpClient;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm.GeoEnterpriseKnowledgeAlgorithmClient;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class GeoEnterpriseKnowledgeServiceImpl implements GeoEnterpriseKnowledgeService {

    private static final int MAX_FILES = 10;
    private static final String IMAGE_PROXY_PREFIX = "/admin-api/geo/enterprise-knowledge/uploads/";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private GeoEnterpriseKnowledgeMapper mapper;
    @Resource
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource
    private GeoKnowledgeBaseService knowledgeBaseService;
    @Resource
    private GeoEnterpriseKnowledgeAlgorithmClient algorithmClient;

    @Override
    public Long create(GeoEnterpriseKnowledgeSaveReqVO createReqVO) {
        GeoEnterpriseKnowledgeDO obj = BeanUtils.toBean(createReqVO, GeoEnterpriseKnowledgeDO.class);
        if (StrUtil.isBlank(obj.getStatus())) {
            obj.setStatus("draft");
        }
        if (obj.getSourcesCount() == null) {
            obj.setSourcesCount(0);
        }
        if (obj.getRevisionsCount() == null) {
            obj.setRevisionsCount(0);
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoEnterpriseKnowledgeSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoEnterpriseKnowledgeDO updateObj = BeanUtils.toBean(updateReqVO, GeoEnterpriseKnowledgeDO.class);
        if (StrUtil.isBlank(updateObj.getStatus())) {
            updateObj.setStatus("draft");
        }
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        GeoEnterpriseKnowledgeDO project = validateExists(id);
        if (project.getAlgorithmProjectId() != null) {
            try {
                algorithmClient.deleteProject(project.getAlgorithmProjectId(), currentContext());
            } catch (Exception ex) {
                log.warn("[GeoEnterpriseKnowledgeService][delete] remote delete failed id={} algoId={} err={}",
                        id, project.getAlgorithmProjectId(), ex.getMessage());
            }
        }
        mapper.deleteById(id);
    }

    @Override
    public GeoEnterpriseKnowledgeDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoEnterpriseKnowledgeDO> getPage(GeoEnterpriseKnowledgePageReqVO pageReqVO) {
        PageResult<GeoEnterpriseKnowledgeDO> page = mapper.selectPage(pageReqVO);
        if (page.getList() != null) {
            for (GeoEnterpriseKnowledgeDO item : page.getList()) {
                if (item.getAlgorithmProjectId() != null
                        && ("queued".equals(item.getStatus()) || "processing".equals(item.getStatus()))) {
                    try {
                        syncStatusBestEffort(item);
                    } catch (Exception ex) {
                        log.debug("[GeoEnterpriseKnowledgeService][getPage] status sync skipped id={} err={}",
                                item.getId(), ex.getMessage());
                    }
                }
            }
        }
        return page;
    }

    @Override
    public GeoEnterpriseKnowledgeSummaryRespVO getSummary() {
        GeoEnterpriseKnowledgeSummaryRespVO vo = new GeoEnterpriseKnowledgeSummaryRespVO();
        vo.setTotal(mapper.selectCount());
        vo.setPreparing(mapper.selectCount(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeDO>()
                .in(GeoEnterpriseKnowledgeDO::getStatus, "draft", "queued", "processing")));
        vo.setReviewing(mapper.selectCount(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeDO>()
                .eq(GeoEnterpriseKnowledgeDO::getStatus, "reviewing")));
        vo.setPublished(mapper.selectCount(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeDO>()
                .eq(GeoEnterpriseKnowledgeDO::getStatus, "published")));
        vo.setFailed(mapper.selectCount(new LambdaQueryWrapperX<GeoEnterpriseKnowledgeDO>()
                .eq(GeoEnterpriseKnowledgeDO::getStatus, "failed")));
        return vo;
    }

    @Override
    public Long createProject(String name, String description, String content, Boolean runAsync, List<MultipartFile> files) {
        List<MultipartFile> validFiles = files == null ? List.of() : files.stream()
                .filter(f -> f != null && !f.isEmpty())
                .toList();
        if (validFiles.size() > MAX_FILES) {
            throw exception(ENTERPRISE_KNOWLEDGE_TOO_MANY_FILES);
        }
        if (validFiles.isEmpty() && StrUtil.isBlank(content)) {
            throw exception(ENTERPRISE_KNOWLEDGE_SOURCE_REQUIRED);
        }

        List<GeoEnterpriseKnowledgeAlgorithmClient.UploadedBinary> binaries = new ArrayList<>();
        for (MultipartFile file : validFiles) {
            try {
                binaries.add(new GeoEnterpriseKnowledgeAlgorithmClient.UploadedBinary(
                        StrUtil.blankToDefault(file.getOriginalFilename(), "document.txt"),
                        StrUtil.blankToDefault(file.getContentType(), "application/octet-stream"),
                        file.getBytes()));
            } catch (IOException ex) {
                log.warn("[GeoEnterpriseKnowledgeService][createProject] read file failed name={} err={}",
                        file.getOriginalFilename(), ex.getMessage());
                throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
            }
        }

        boolean asyncFlag = runAsync == null || runAsync;
        AlgorithmContextHolder ctx = buildContext();
        JsonNode created = algorithmClient.createProject(
                new GeoEnterpriseKnowledgeAlgorithmClient.CreateProjectRequest(
                        StrUtil.trimToNull(name),
                        StrUtil.trimToNull(description),
                        StrUtil.isBlank(content) ? null : content,
                        ctx.contentLanguage(),
                        asyncFlag,
                        binaries
                ),
                ctx.context()
        );

        Long algoId = created.hasNonNull("id") ? created.get("id").asLong() : null;
        String resolvedName = StrUtil.blankToDefault(
                JsonUtils.getText(created, "name"),
                StrUtil.blankToDefault(StrUtil.trim(name), "Untitled project"));
        String resolvedDesc = StrUtil.blankToDefault(
                JsonUtils.getText(created, "description"),
                StrUtil.nullToEmpty(StrUtil.trim(description)));
        String status = StrUtil.blankToDefault(JsonUtils.getText(created, "status"), asyncFlag ? "queued" : "reviewing");

        GeoEnterpriseKnowledgeDO entity = new GeoEnterpriseKnowledgeDO();
        entity.setName(StrUtil.maxLength(resolvedName, 250));
        entity.setDescription(StrUtil.maxLength(resolvedDesc, 500));
        entity.setStatus(status);
        entity.setAlgorithmProjectId(algoId);
        entity.setDraftContent(StrUtil.nullToEmpty(JsonUtils.getText(created, "draft_content")));
        entity.setStructuredJson(nodeToJson(created.get("structured_json")));
        entity.setValidationJson(nodeToJson(created.get("validation_json")));
        entity.setSourcesCount(binaries.size() + (StrUtil.isNotBlank(content) ? 1 : 0));
        entity.setRevisionsCount(StrUtil.isNotBlank(entity.getDraftContent()) ? 1 : 0);
        entity.setErrorMessage(StrUtil.nullToEmpty(JsonUtils.getText(created, "error_message")));
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    public GeoEnterpriseKnowledgeDetailRespVO getDetail(Long id) {
        GeoEnterpriseKnowledgeDO project = validateExists(id);
        GeoEnterpriseKnowledgeDetailRespVO resp = new GeoEnterpriseKnowledgeDetailRespVO();

        if (project.getAlgorithmProjectId() != null) {
            try {
                JsonNode remote = algorithmClient.getProject(project.getAlgorithmProjectId(), currentContext());
                JsonNode remoteProject = remote.hasNonNull("project") ? remote.get("project") : remote;
                List<GeoEnterpriseKnowledgeDetailRespVO.SourceVO> sources = parseSources(remote.get("sources"));
                List<GeoEnterpriseKnowledgeDetailRespVO.RevisionVO> revisions = parseRevisions(remote.get("revisions"));
                List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> validations =
                        parseValidationItems(remoteProject.get("validation_json"));

                // 同步算法最新状态到本地表
                project.setStatus(StrUtil.blankToDefault(JsonUtils.getText(remoteProject, "status"), project.getStatus()));
                String remoteDraft = JsonUtils.getText(remoteProject, "draft_content");
                if (remoteDraft != null) {
                    project.setDraftContent(rewriteUploadsToProxy(remoteDraft));
                }
                if (remoteProject.has("structured_json") && !remoteProject.get("structured_json").isNull()) {
                    project.setStructuredJson(nodeToJson(remoteProject.get("structured_json")));
                }
                if (remoteProject.has("validation_json") && !remoteProject.get("validation_json").isNull()) {
                    project.setValidationJson(nodeToJson(remoteProject.get("validation_json")));
                }
                project.setSourcesCount(sources.size());
                project.setRevisionsCount(revisions.size());
                project.setErrorMessage(StrUtil.nullToEmpty(JsonUtils.getText(remoteProject, "error_message")));
                mapper.updateById(project);

                resp.setSources(sources);
                resp.setRevisions(revisions);
                resp.setValidationItems(validations);
                resp.setProgress(parseProgress(remoteProject.get("structured_json"), project));
            } catch (Exception ex) {
                log.warn("[GeoEnterpriseKnowledgeService][getDetail] remote sync failed id={} algoId={} err={}",
                        id, project.getAlgorithmProjectId(), ex.getMessage());
                resp.setValidationItems(parseValidationItemsFromJson(project.getValidationJson()));
                resp.setProgress(parseProgressFromJson(project.getStructuredJson(), project));
            }
        } else {
            resp.setValidationItems(parseValidationItemsFromJson(project.getValidationJson()));
            resp.setProgress(parseProgressFromJson(project.getStructuredJson(), project));
        }

        resp.setProject(BeanUtils.toBean(project, GeoEnterpriseKnowledgeRespVO.class));
        resp.setDraftReady(StrUtil.isNotBlank(project.getDraftContent()));
        return resp;
    }

    @Override
    public GeoEnterpriseKnowledgeStatusRespVO getStatus(Long id) {
        GeoEnterpriseKnowledgeDO project = validateExists(id);
        if (project.getAlgorithmProjectId() != null) {
            JsonNode remote = algorithmClient.getStatus(project.getAlgorithmProjectId(), currentContext());
            String status = StrUtil.blankToDefault(JsonUtils.getText(remote, "status"), project.getStatus());
            boolean draftReady = remote.hasNonNull("draft_ready") && remote.get("draft_ready").asBoolean();
            boolean reload = remote.hasNonNull("reload") && remote.get("reload").asBoolean();
            String errMsg = StrUtil.nullToEmpty(JsonUtils.getText(remote, "error_message"));
            int sourcesCount = remote.hasNonNull("sources_count")
                    ? remote.get("sources_count").asInt() : safeInt(project.getSourcesCount());
            int revisionsCount = remote.hasNonNull("revisions_count")
                    ? remote.get("revisions_count").asInt() : safeInt(project.getRevisionsCount());

            project.setStatus(status);
            project.setErrorMessage(errMsg);
            project.setSourcesCount(sourcesCount);
            project.setRevisionsCount(revisionsCount);
            if (remote.hasNonNull("progress")) {
                project.setStructuredJson("{\"draft_generation\":" + nodeToJson(remote.get("progress")) + "}");
            }
            mapper.updateById(project);

            GeoEnterpriseKnowledgeStatusRespVO vo = new GeoEnterpriseKnowledgeStatusRespVO();
            vo.setStatus(status);
            vo.setDraftReady(draftReady);
            vo.setReload(reload);
            vo.setErrorMessage(errMsg);
            vo.setSourcesCount(sourcesCount);
            vo.setRevisionsCount(revisionsCount);
            vo.setProgress(parseProgressNode(remote.get("progress"), project));
            return vo;
        }

        boolean draftReady = StrUtil.isNotBlank(project.getDraftContent());
        GeoEnterpriseKnowledgeStatusRespVO vo = new GeoEnterpriseKnowledgeStatusRespVO();
        vo.setStatus(project.getStatus());
        vo.setDraftReady(draftReady);
        vo.setReload("reviewing".equals(project.getStatus()) || "published".equals(project.getStatus())
                || "failed".equals(project.getStatus()));
        vo.setErrorMessage(StrUtil.nullToEmpty(project.getErrorMessage()));
        vo.setSourcesCount(safeInt(project.getSourcesCount()));
        vo.setRevisionsCount(safeInt(project.getRevisionsCount()));
        vo.setProgress(parseProgressFromJson(project.getStructuredJson(), project));
        return vo;
    }

    @Override
    public GeoEnterpriseKnowledgeAutosaveRespVO autosave(GeoEnterpriseKnowledgeDraftReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        String content = reqVO.getContent();
        GeoEnterpriseKnowledgeAutosaveRespVO resp = new GeoEnterpriseKnowledgeAutosaveRespVO();

        if (project.getAlgorithmProjectId() != null) {
            JsonNode remote = algorithmClient.autosave(project.getAlgorithmProjectId(), content, currentContext());
            List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> items =
                    parseValidationItems(remote.get("validation_items"));
            project.setDraftContent(content);
            project.setValidationJson(JsonUtils.toJsonString(items));
            if ("published".equals(project.getStatus())) {
                project.setStatus("reviewing");
            }
            mapper.updateById(project);

            resp.setSavedAt(StrUtil.blankToDefault(JsonUtils.getText(remote, "saved_at"),
                    LocalDateTime.now().format(TIME_FMT)));
            resp.setValidationItems(items);
            resp.setValidationCount(items.size());
            return resp;
        }

        project.setDraftContent(content);
        if ("published".equals(project.getStatus())) {
            project.setStatus("reviewing");
        }
        mapper.updateById(project);
        resp.setSavedAt(LocalDateTime.now().format(TIME_FMT));
        resp.setValidationItems(List.of());
        resp.setValidationCount(0);
        return resp;
    }

    @Override
    public GeoEnterpriseKnowledgeValidateRespVO validateDraft(GeoEnterpriseKnowledgeDraftReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        String content = reqVO.getContent();
        List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> items = List.of();
        if (project.getAlgorithmProjectId() != null) {
            JsonNode remote = algorithmClient.validateDraft(project.getAlgorithmProjectId(), content, currentContext());
            items = parseValidationItems(remote.get("validation_items"));
        }
        project.setDraftContent(content);
        project.setValidationJson(JsonUtils.toJsonString(items));
        mapper.updateById(project);

        GeoEnterpriseKnowledgeValidateRespVO resp = new GeoEnterpriseKnowledgeValidateRespVO();
        resp.setValidationItems(items);
        resp.setValidationCount(items.size());
        return resp;
    }

    @Override
    public GeoEnterpriseKnowledgeImageUploadRespVO uploadEditorImage(Long id, MultipartFile image, String alt) {
        GeoEnterpriseKnowledgeDO project = validateExists(id);
        if (image == null || image.isEmpty()) {
            throw exception(ENTERPRISE_KNOWLEDGE_IMAGE_REQUIRED);
        }
        if (project.getAlgorithmProjectId() == null) {
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
        byte[] bytes;
        try {
            bytes = image.getBytes();
        } catch (IOException ex) {
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
        GeoEnterpriseKnowledgeAlgorithmClient.UploadedBinary binary =
                new GeoEnterpriseKnowledgeAlgorithmClient.UploadedBinary(
                        StrUtil.blankToDefault(image.getOriginalFilename(), "image.png"),
                        StrUtil.blankToDefault(image.getContentType(), "image/png"),
                        bytes);
        JsonNode remote = algorithmClient.uploadEditorImage(
                project.getAlgorithmProjectId(), binary, alt, currentContext());
        JsonNode img = remote.hasNonNull("image") ? remote.get("image") : remote;

        String rawUrl = StrUtil.nullToEmpty(JsonUtils.getText(img, "url"));
        String storagePath = StrUtil.nullToEmpty(JsonUtils.getText(img, "storage_path"));
        String resolvedUrl = toProxyImageUrl(rawUrl, storagePath);
        String resolvedAlt = StrUtil.blankToDefault(JsonUtils.getText(img, "alt"),
                StrUtil.blankToDefault(alt, "image"));
        String safeAlt = resolvedAlt.replace("]", "\\]").replace("\r", " ").replace("\n", " ");

        GeoEnterpriseKnowledgeImageUploadRespVO resp = new GeoEnterpriseKnowledgeImageUploadRespVO();
        resp.setUrl(resolvedUrl);
        resp.setStoragePath(storagePath);
        resp.setOriginalName(StrUtil.nullToEmpty(JsonUtils.getText(img, "original_name")));
        resp.setAlt(resolvedAlt);
        resp.setMarkdown("![" + safeAlt + "](" + resolvedUrl + ")");
        resp.setWidth(img.hasNonNull("width") ? img.get("width").asInt() : 0);
        resp.setHeight(img.hasNonNull("height") ? img.get("height").asInt() : 0);
        resp.setFileSize(img.hasNonNull("file_size") ? img.get("file_size").asLong() : image.getSize());
        return resp;
    }

    @Override
    public GeoEnterpriseKnowledgeDetailRespVO restoreRevision(GeoEnterpriseKnowledgeRestoreReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        if (project.getAlgorithmProjectId() != null) {
            algorithmClient.restoreRevision(project.getAlgorithmProjectId(), reqVO.getRevisionId(), currentContext());
        }
        return getDetail(reqVO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long id) {
        GeoEnterpriseKnowledgePublishReqVO req = new GeoEnterpriseKnowledgePublishReqVO();
        req.setId(id);
        return publishProject(req).getKnowledgeBaseId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoEnterpriseKnowledgePublishRespVO publishProject(GeoEnterpriseKnowledgePublishReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        String content = StrUtil.isNotBlank(reqVO.getContent())
                ? reqVO.getContent().trim()
                : StrUtil.trim(StrUtil.nullToEmpty(project.getDraftContent()));
        if (StrUtil.isBlank(content)) {
            throw exception(ENTERPRISE_KNOWLEDGE_EMPTY);
        }

        String chunkError = "";
        if (project.getAlgorithmProjectId() != null) {
            JsonNode remote = algorithmClient.publish(project.getAlgorithmProjectId(), content, currentContext());
            chunkError = StrUtil.nullToEmpty(JsonUtils.getText(remote, "chunk_error"));
        }

        // 同步写入或更新本地正式知识库 + 切片
        GeoKnowledgeBaseDO kb = project.getPublishedKnowledgeBaseId() != null
                ? knowledgeBaseMapper.selectById(project.getPublishedKnowledgeBaseId())
                : null;
        int charCount = content.length();
        int wordCount = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
        if (kb == null) {
            kb = new GeoKnowledgeBaseDO();
            kb.setName(project.getName());
            kb.setDescription(StrUtil.nullToEmpty(project.getDescription()));
            kb.setContent(content);
            kb.setSourceName(project.getName());
            kb.setSourceType("enterprise_knowledge");
            kb.setReviewStatus("reviewed");
            kb.setRiskLevel("low");
            kb.setCharacterCount(charCount);
            kb.setWordCount(wordCount);
            kb.setChunkCount(0);
            kb.setVectorizedChunkCount(0);
            knowledgeBaseMapper.insert(kb);
        } else {
            kb.setName(project.getName());
            kb.setDescription(StrUtil.nullToEmpty(project.getDescription()));
            kb.setContent(content);
            kb.setReviewStatus("reviewed");
            kb.setCharacterCount(charCount);
            kb.setWordCount(wordCount);
            knowledgeBaseMapper.updateById(kb);
        }
        knowledgeBaseService.refreshChunks(kb.getId());
        GeoKnowledgeBaseDO refreshedKb = knowledgeBaseMapper.selectById(kb.getId());
        int localChunkCount = refreshedKb != null && refreshedKb.getChunkCount() != null
                ? refreshedKb.getChunkCount() : 0;

        project.setDraftContent(content);
        project.setStatus("published");
        project.setPublishedKnowledgeBaseId(kb.getId());
        project.setErrorMessage(chunkError);
        mapper.updateById(project);

        GeoEnterpriseKnowledgePublishRespVO resp = new GeoEnterpriseKnowledgePublishRespVO();
        resp.setKnowledgeBaseId(kb.getId());
        resp.setChunkCount(localChunkCount);
        resp.setChunkError(chunkError);
        return resp;
    }

    @Override
    public GeoEnterpriseKnowledgeAlgorithmClient.BinaryPayload fetchUploadedImage(String relativePath) {
        if (StrUtil.isBlank(relativePath) || relativePath.contains("..") || relativePath.contains("\\")) {
            return null;
        }
        return algorithmClient.fetchUpload(relativePath);
    }

    private void syncStatusBestEffort(GeoEnterpriseKnowledgeDO item) {
        JsonNode remote = algorithmClient.getStatus(item.getAlgorithmProjectId(), currentContext());
        String status = StrUtil.blankToDefault(JsonUtils.getText(remote, "status"), item.getStatus());
        int sourcesCount = remote.hasNonNull("sources_count")
                ? remote.get("sources_count").asInt() : safeInt(item.getSourcesCount());
        int revisionsCount = remote.hasNonNull("revisions_count")
                ? remote.get("revisions_count").asInt() : safeInt(item.getRevisionsCount());
        String errMsg = StrUtil.nullToEmpty(JsonUtils.getText(remote, "error_message"));
        boolean changed = !StrUtil.equals(status, item.getStatus())
                || sourcesCount != safeInt(item.getSourcesCount())
                || revisionsCount != safeInt(item.getRevisionsCount())
                || !StrUtil.equals(errMsg, StrUtil.nullToEmpty(item.getErrorMessage()));
        if (changed) {
            item.setStatus(status);
            item.setSourcesCount(sourcesCount);
            item.setRevisionsCount(revisionsCount);
            item.setErrorMessage(errMsg);
            mapper.updateById(item);
        }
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

    private GeoEnterpriseKnowledgeAlgorithmClient.AlgorithmContext currentContext() {
        return buildContext().context();
    }

    private AlgorithmContextHolder buildContext() {
        Long tenantId = TenantContextHolder.getTenantId();
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String lang = AlgorithmHttpClient.isChineseLocale() ? "zh-CN" : "en-US";
        return new AlgorithmContextHolder(
                new GeoEnterpriseKnowledgeAlgorithmClient.AlgorithmContext(
                        tenantId != null && tenantId >= 1 ? tenantId : 1L,
                        userId != null && userId >= 1 ? userId : 1L,
                        "admin",
                        lang
                ),
                lang
        );
    }

    private static String toProxyImageUrl(String rawUrl, String storagePath) {
        if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
            return rawUrl;
        }
        if (rawUrl.startsWith("/uploads/")) {
            return IMAGE_PROXY_PREFIX + StrUtil.removePrefix(rawUrl, "/uploads/");
        }
        if (StrUtil.isNotBlank(storagePath)) {
            String normalized = StrUtil.removePrefix(storagePath, "/");
            normalized = StrUtil.removePrefix(normalized, "uploads/");
            return IMAGE_PROXY_PREFIX + normalized;
        }
        return rawUrl;
    }

    private static String rewriteUploadsToProxy(String markdown) {
        if (StrUtil.isBlank(markdown)) {
            return markdown;
        }
        return markdown.replace("](/uploads/", "](" + IMAGE_PROXY_PREFIX);
    }

    private static List<GeoEnterpriseKnowledgeDetailRespVO.SourceVO> parseSources(JsonNode node) {
        List<GeoEnterpriseKnowledgeDetailRespVO.SourceVO> list = new ArrayList<>();
        if (node == null || !node.isArray()) {
            return list;
        }
        for (JsonNode item : node) {
            GeoEnterpriseKnowledgeDetailRespVO.SourceVO vo = new GeoEnterpriseKnowledgeDetailRespVO.SourceVO();
            vo.setId(item.hasNonNull("id") ? item.get("id").asLong() : null);
            vo.setOriginalName(StrUtil.nullToEmpty(JsonUtils.getText(item, "original_name")));
            vo.setFilePath(StrUtil.nullToEmpty(JsonUtils.getText(item, "file_path")));
            vo.setFileType(StrUtil.blankToDefault(JsonUtils.getText(item, "file_type"), "text"));
            vo.setContent(StrUtil.nullToEmpty(JsonUtils.getText(item, "content")));
            vo.setCharacterCount(item.hasNonNull("character_count") ? item.get("character_count").asInt() : 0);
            vo.setSortOrder(item.hasNonNull("sort_order") ? item.get("sort_order").asInt() : 0);
            list.add(vo);
        }
        return list;
    }

    private static List<GeoEnterpriseKnowledgeDetailRespVO.RevisionVO> parseRevisions(JsonNode node) {
        List<GeoEnterpriseKnowledgeDetailRespVO.RevisionVO> list = new ArrayList<>();
        if (node == null || !node.isArray()) {
            return list;
        }
        for (JsonNode item : node) {
            GeoEnterpriseKnowledgeDetailRespVO.RevisionVO vo = new GeoEnterpriseKnowledgeDetailRespVO.RevisionVO();
            vo.setId(item.hasNonNull("id") ? item.get("id").asLong() : null);
            vo.setSummary(StrUtil.nullToEmpty(JsonUtils.getText(item, "summary")));
            vo.setSource(StrUtil.blankToDefault(JsonUtils.getText(item, "source"), "manual"));
            vo.setContentHash(StrUtil.nullToEmpty(JsonUtils.getText(item, "content_hash")));
            vo.setCreatedByAdminId(item.hasNonNull("created_by_admin_id") ? item.get("created_by_admin_id").asLong() : null);
            vo.setCreatedAt(StrUtil.nullToEmpty(JsonUtils.getText(item, "created_at")));
            list.add(vo);
        }
        return list;
    }

    private static List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> parseValidationItems(JsonNode node) {
        List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> list = new ArrayList<>();
        if (node == null || !node.isArray()) {
            return list;
        }
        for (JsonNode item : node) {
            GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO vo =
                    new GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO();
            vo.setSection(StrUtil.nullToEmpty(JsonUtils.getText(item, "section")));
            vo.setLevel(StrUtil.blankToDefault(JsonUtils.getText(item, "level"), "info"));
            vo.setMessage(StrUtil.nullToEmpty(JsonUtils.getText(item, "message")));
            list.add(vo);
        }
        return list;
    }

    private static List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> parseValidationItemsFromJson(String json) {
        if (StrUtil.isBlank(json) || !JsonUtils.isJson(json)) {
            return List.of();
        }
        try {
            return parseValidationItems(JsonUtils.parseTree(json));
        } catch (RuntimeException ex) {
            return List.of();
        }
    }

    private static GeoEnterpriseKnowledgeDetailRespVO.ProgressVO parseProgress(JsonNode structuredNode,
                                                                               GeoEnterpriseKnowledgeDO project) {
        JsonNode dg = structuredNode != null && structuredNode.hasNonNull("draft_generation")
                ? structuredNode.get("draft_generation") : null;
        return parseProgressNode(dg, project);
    }

    private static GeoEnterpriseKnowledgeDetailRespVO.ProgressVO parseProgressFromJson(String structuredJson,
                                                                                       GeoEnterpriseKnowledgeDO project) {
        if (StrUtil.isBlank(structuredJson) || !JsonUtils.isJson(structuredJson)) {
            return parseProgressNode(null, project);
        }
        try {
            return parseProgress(JsonUtils.parseTree(structuredJson), project);
        } catch (RuntimeException ex) {
            return parseProgressNode(null, project);
        }
    }

    private static GeoEnterpriseKnowledgeDetailRespVO.ProgressVO parseProgressNode(JsonNode progressNode,
                                                                                   GeoEnterpriseKnowledgeDO project) {
        String status = StrUtil.blankToDefault(project.getStatus(), "draft");
        int fallbackProgress = switch (status) {
            case "queued" -> 8;
            case "processing" -> 45;
            case "reviewing", "published", "failed" -> 100;
            default -> 0;
        };
        GeoEnterpriseKnowledgeDetailRespVO.ProgressVO vo = new GeoEnterpriseKnowledgeDetailRespVO.ProgressVO();
        if (progressNode != null && progressNode.isObject()) {
            vo.setStep(StrUtil.blankToDefault(JsonUtils.getText(progressNode, "step"), status));
            vo.setProgress(progressNode.hasNonNull("progress")
                    ? progressNode.get("progress").asInt() : fallbackProgress);
            vo.setMessage(StrUtil.nullToEmpty(JsonUtils.getText(progressNode, "message")));
            vo.setUpdatedAt(StrUtil.nullToEmpty(JsonUtils.getText(progressNode, "updated_at")));
            return vo;
        }
        vo.setStep("reviewing".equals(status) || "published".equals(status) ? "completed" : status);
        vo.setProgress(fallbackProgress);
        vo.setMessage(StrUtil.nullToEmpty(project.getErrorMessage()));
        vo.setUpdatedAt(project.getUpdateTime() != null ? project.getUpdateTime().format(TIME_FMT) : "");
        return vo;
    }

    private static String nodeToJson(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        return JsonUtils.toJsonString(node);
    }

    private static int safeInt(Integer val) {
        return val == null ? 0 : val;
    }

    private record AlgorithmContextHolder(
            GeoEnterpriseKnowledgeAlgorithmClient.AlgorithmContext context,
            String contentLanguage
    ) {}

}
