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
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeRevisionDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeSourceDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeRevisionMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.enterpriseknowledge.GeoEnterpriseKnowledgeSourceMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.knowledge.GeoKnowledgeBaseMapper;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm.GeoEnterpriseKnowledgeAlgorithmClient;
import cn.iocoder.yudao.module.geo.service.knowledge.GeoKnowledgeBaseService;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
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
    private GeoEnterpriseKnowledgeSourceMapper sourceMapper;
    @Resource
    private GeoEnterpriseKnowledgeRevisionMapper revisionMapper;
    @Resource
    private GeoKnowledgeBaseMapper knowledgeBaseMapper;
    @Resource
    private GeoKnowledgeBaseService knowledgeBaseService;
    @Resource
    private GeoEnterpriseKnowledgeAlgorithmClient algorithmClient;
    @Resource
    private FileApi fileApi;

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
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        if (sourceMapper != null) {
            sourceMapper.deleteByProjectId(id);
        }
        if (revisionMapper != null) {
            revisionMapper.deleteByProjectId(id);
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

        // 本地持久化来源列表，后续详情读取不再依赖算法侧
        if (sourceMapper != null) {
            if (StrUtil.isNotBlank(content)) {
                GeoEnterpriseKnowledgeSourceDO src = new GeoEnterpriseKnowledgeSourceDO();
                src.setProjectId(entity.getId());
                src.setOriginalName("Manual input");
                src.setFileType("text");
                src.setContent(content);
                src.setCharacterCount(content.length());
                sourceMapper.insert(src);
            }
            for (GeoEnterpriseKnowledgeAlgorithmClient.UploadedBinary bin : binaries) {
                GeoEnterpriseKnowledgeSourceDO src = new GeoEnterpriseKnowledgeSourceDO();
                src.setProjectId(entity.getId());
                src.setOriginalName(StrUtil.maxLength(StrUtil.blankToDefault(bin.filename(), "upload"), 255));
                src.setFileType(detectSourceFileType(bin.filename()));
                String textPreview = isTextLikeFilename(bin.filename())
                        ? new String(bin.bytes(), java.nio.charset.StandardCharsets.UTF_8) : "";
                src.setContent(textPreview);
                src.setCharacterCount(textPreview.length());
                sourceMapper.insert(src);
            }
        }
        return entity.getId();
    }

    @Override
    public GeoEnterpriseKnowledgeDetailRespVO getDetail(Long id) {
        GeoEnterpriseKnowledgeDO project = validateExists(id);
        GeoEnterpriseKnowledgeDetailRespVO resp = new GeoEnterpriseKnowledgeDetailRespVO();

        // 仅在 AI 异步生成初稿阶段或本地尚未落库初稿时，从算法拉取一次生成结果并持久化到我方 MySQL
        boolean needsInitialPull = project.getAlgorithmProjectId() != null
                && (StrUtil.isBlank(project.getDraftContent())
                || "queued".equals(project.getStatus())
                || "processing".equals(project.getStatus()));
        if (needsInitialPull) {
            try {
                JsonNode remote = algorithmClient.getProject(project.getAlgorithmProjectId(), currentContext());
                JsonNode remoteProject = remote.hasNonNull("project") ? remote.get("project") : remote;
                List<GeoEnterpriseKnowledgeDetailRespVO.SourceVO> remoteSources = parseSources(remote.get("sources"));
                List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> validations =
                        parseValidationItems(remoteProject.get("validation_json"));

                project.setStatus(StrUtil.blankToDefault(JsonUtils.getText(remoteProject, "status"), project.getStatus()));
                String remoteDraft = JsonUtils.getText(remoteProject, "draft_content");
                boolean justPulledDraft = StrUtil.isBlank(project.getDraftContent()) && StrUtil.isNotBlank(remoteDraft);
                if (justPulledDraft) {
                    project.setDraftContent(rewriteUploadsToProxy(remoteDraft));
                }
                if (remoteProject.has("structured_json") && !remoteProject.get("structured_json").isNull()) {
                    project.setStructuredJson(nodeToJson(remoteProject.get("structured_json")));
                }
                if (!validations.isEmpty()) {
                    project.setValidationJson(JsonUtils.toJsonString(validations));
                }
                project.setErrorMessage(StrUtil.nullToEmpty(JsonUtils.getText(remoteProject, "error_message")));

                // 持久化原始资料到本地表（仅首次为空时写入）
                if (sourceMapper != null && !remoteSources.isEmpty()
                        && sourceMapper.selectListByProjectId(id).isEmpty()) {
                    for (GeoEnterpriseKnowledgeDetailRespVO.SourceVO s : remoteSources) {
                        GeoEnterpriseKnowledgeSourceDO srcDo = new GeoEnterpriseKnowledgeSourceDO();
                        srcDo.setProjectId(id);
                        srcDo.setOriginalName(StrUtil.blankToDefault(s.getOriginalName(), "source"));
                        srcDo.setFileType(StrUtil.blankToDefault(s.getFileType(), "text"));
                        srcDo.setContent(StrUtil.nullToEmpty(s.getContent()));
                        srcDo.setCharacterCount(srcDo.getContent().length());
                        sourceMapper.insert(srcDo);
                    }
                    project.setSourcesCount(remoteSources.size());
                }

                // 首次拉到 AI 初稿时，写入一条本地初始修订记录
                if (justPulledDraft && revisionMapper != null
                        && revisionMapper.selectListByProjectId(id).isEmpty()) {
                    insertRevision(id, GeoEnterpriseKnowledgeRevisionDO.SOURCE_AI_GENERATE,
                            "", project.getDraftContent(), false);
                    project.setRevisionsCount(1);
                }

                mapper.updateById(project);
                resp.setProgress(parseProgress(remoteProject.get("structured_json"), project));
            } catch (Exception ex) {
                log.warn("[GeoEnterpriseKnowledgeService][getDetail] remote sync failed id={} algoId={} err={}",
                        id, project.getAlgorithmProjectId(), ex.getMessage());
                resp.setProgress(parseProgressFromJson(project.getStructuredJson(), project));
            }
        } else {
            resp.setProgress(parseProgressFromJson(project.getStructuredJson(), project));
        }

        // 所有展示数据均从本地 MySQL 读取
        List<GeoEnterpriseKnowledgeDetailRespVO.SourceVO> localSources = sourceMapper == null ? List.of() :
                sourceMapper.selectListByProjectId(id).stream().map(s -> {
                    GeoEnterpriseKnowledgeDetailRespVO.SourceVO vo = new GeoEnterpriseKnowledgeDetailRespVO.SourceVO();
                    vo.setId(s.getId());
                    vo.setOriginalName(s.getOriginalName());
                    vo.setFileType(s.getFileType());
                    vo.setCharacterCount(safeInt(s.getCharacterCount()));
                    vo.setContent(s.getContent());
                    return vo;
                }).toList();
        List<GeoEnterpriseKnowledgeDetailRespVO.RevisionVO> localRevisions = revisionMapper == null ? List.of() :
                revisionMapper.selectListByProjectId(id).stream().map(r -> {
                    GeoEnterpriseKnowledgeDetailRespVO.RevisionVO vo = new GeoEnterpriseKnowledgeDetailRespVO.RevisionVO();
                    vo.setId(r.getId());
                    vo.setSource(r.getSource());
                    vo.setSummary(r.getSummary());
                    vo.setContent(StrUtil.nullToEmpty(r.getContent()));
                    vo.setPublishedToLibrary(Boolean.TRUE.equals(r.getPublishedToLibrary()));
                    vo.setCreatedAt(r.getCreateTime() != null ? r.getCreateTime().format(TIME_FMT) : "");
                    return vo;
                }).toList();

        resp.setSources(localSources);
        resp.setRevisions(localRevisions);
        resp.setValidationItems(parseValidationItemsFromJson(project.getValidationJson()));
        GeoEnterpriseKnowledgeRespVO projectVo = BeanUtils.toBean(project, GeoEnterpriseKnowledgeRespVO.class);
        boolean kbExists = false;
        if (project.getPublishedKnowledgeBaseId() != null) {
            kbExists = knowledgeBaseMapper.selectById(project.getPublishedKnowledgeBaseId()) != null;
            if (!kbExists) {
                // 幽灵指针：详情展示按未发布，落库解绑避免前端误链
                Long ghostId = project.getPublishedKnowledgeBaseId();
                mapper.clearPublishedKnowledgeBaseId(ghostId);
                project.setPublishedKnowledgeBaseId(null);
                projectVo.setPublishedKnowledgeBaseId(null);
            }
        }
        projectVo.setPublishedKnowledgeBaseExists(kbExists);
        resp.setProject(projectVo);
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
    @Transactional(rollbackFor = Exception.class)
    public GeoEnterpriseKnowledgeAutosaveRespVO autosave(GeoEnterpriseKnowledgeDraftReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        String content = StrUtil.nullToEmpty(reqVO.getContent());
        List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> items = runLocalValidation(content);

        // 修改记录仅「立即保存」且正文相对上次有变化时写入；发布前静默落库不记
        boolean contentChanged = !StrUtil.equals(StrUtil.nullToEmpty(project.getDraftContent()), content);
        if (Boolean.TRUE.equals(reqVO.getRecordRevision()) && contentChanged && revisionMapper != null) {
            // 仅存用户自定义提交说明；系统默认标题由前端按 source 做双语
            String summary = StrUtil.nullToEmpty(StrUtil.trim(reqVO.getRevisionSummary()));
            insertRevision(project.getId(), GeoEnterpriseKnowledgeRevisionDO.SOURCE_MANUAL,
                    summary, content, false);
            project.setRevisionsCount(safeInt(project.getRevisionsCount()) + 1);
        }

        project.setDraftContent(content);
        project.setValidationJson(JsonUtils.toJsonString(items));
        if ("published".equals(project.getStatus())) {
            project.setStatus("reviewing");
        }
        mapper.updateById(project);

        GeoEnterpriseKnowledgeAutosaveRespVO resp = new GeoEnterpriseKnowledgeAutosaveRespVO();
        resp.setSavedAt(LocalDateTime.now().format(TIME_FMT));
        resp.setValidationItems(items);
        resp.setValidationCount(items.size());
        return resp;
    }

    @Override
    public GeoEnterpriseKnowledgeValidateRespVO validateDraft(GeoEnterpriseKnowledgeDraftReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        String content = StrUtil.nullToEmpty(reqVO.getContent());
        List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> items = runLocalValidation(content);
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
        validateExists(id);
        if (image == null || image.isEmpty()) {
            throw exception(ENTERPRISE_KNOWLEDGE_IMAGE_REQUIRED);
        }
        byte[] bytes;
        try {
            bytes = image.getBytes();
        } catch (IOException ex) {
            throw exception(ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED);
        }
        String originalName = StrUtil.blankToDefault(image.getOriginalFilename(), "image.png");
        String contentType = StrUtil.blankToDefault(image.getContentType(), "image/png");
        String url = fileApi.createFile(bytes, originalName, "geo/enterprise-knowledge", contentType);
        String resolvedAlt = StrUtil.blankToDefault(alt, originalName);
        String safeAlt = resolvedAlt.replace("]", "\\]").replace("\r", " ").replace("\n", " ");

        GeoEnterpriseKnowledgeImageUploadRespVO resp = new GeoEnterpriseKnowledgeImageUploadRespVO();
        resp.setUrl(url);
        resp.setStoragePath(url);
        resp.setOriginalName(originalName);
        resp.setAlt(resolvedAlt);
        resp.setMarkdown("![" + safeAlt + "](" + url + ")");
        resp.setWidth(0);
        resp.setHeight(0);
        resp.setFileSize(image.getSize());
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoEnterpriseKnowledgeDetailRespVO restoreRevision(GeoEnterpriseKnowledgeRestoreReqVO reqVO) {
        GeoEnterpriseKnowledgeDO project = validateExists(reqVO.getId());
        GeoEnterpriseKnowledgeRevisionDO target = requireRevision(project.getId(), reqVO.getRevisionId());
        String restoredContent = StrUtil.nullToEmpty(target.getContent());
        boolean contentChanged = !StrUtil.equals(StrUtil.nullToEmpty(project.getDraftContent()), restoredContent);
        project.setDraftContent(restoredContent);
        if ("published".equals(project.getStatus())) {
            project.setStatus("reviewing");
        }
        if (contentChanged) {
            insertRevision(project.getId(), GeoEnterpriseKnowledgeRevisionDO.SOURCE_RESTORE,
                    "", restoredContent, false);
            project.setRevisionsCount(safeInt(project.getRevisionsCount()) + 1);
        }
        project.setValidationJson(JsonUtils.toJsonString(runLocalValidation(restoredContent)));
        mapper.updateById(project);
        return getDetail(reqVO.getId());
    }

    /** 本地结构与合规快速校验（不依赖算法服务） */
    private static List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> runLocalValidation(String content) {
        List<GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO> items = new ArrayList<>();
        String text = StrUtil.nullToEmpty(content).trim();
        if (text.isEmpty()) {
            GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO item = new GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO();
            item.setLevel("danger");
            item.setSection("Overall");
            item.setMessage("Draft content is empty.");
            items.add(item);
            return items;
        }
        if (!text.contains("#")) {
            GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO item = new GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO();
            item.setLevel("warning");
            item.setSection("Structure");
            item.setMessage("Add Markdown headings (# / ##) to improve structured chunking.");
            items.add(item);
        }
        if (text.contains("TODO") || text.contains("TBD") || text.contains("待补充") || text.contains("待确认")) {
            GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO item = new GeoEnterpriseKnowledgeDetailRespVO.ValidationItemVO();
            item.setLevel("warning");
            item.setSection("Completeness");
            item.setMessage("Found unfinished placeholders (TODO / TBD / 待补充 / 待确认).");
            items.add(item);
        }
        return items;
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
        GeoEnterpriseKnowledgeRevisionDO fromRevision = null;
        String content;
        if (reqVO.getRevisionId() != null) {
            fromRevision = requireRevision(project.getId(), reqVO.getRevisionId());
            content = StrUtil.trim(StrUtil.nullToEmpty(fromRevision.getContent()));
        } else if (StrUtil.isNotBlank(reqVO.getContent())) {
            content = reqVO.getContent().trim();
        } else {
            content = StrUtil.trim(StrUtil.nullToEmpty(project.getDraftContent()));
        }
        if (StrUtil.isBlank(content)) {
            throw exception(ENTERPRISE_KNOWLEDGE_EMPTY);
        }

        // 直接写入或更新本地正式知识库 + 本地切片（发布不依赖算法）
        Long boundKbId = project.getPublishedKnowledgeBaseId();
        GeoKnowledgeBaseDO kb = boundKbId != null ? knowledgeBaseMapper.selectById(boundKbId) : null;
        boolean reboundAfterMissing = boundKbId != null && kb == null;
        if (reboundAfterMissing) {
            // 原知识库已删：清空幽灵指针，按首次新建
            mapper.clearPublishedKnowledgeBaseId(boundKbId);
            project.setPublishedKnowledgeBaseId(null);
        }
        boolean overwritten = kb != null;
        int charCount = content.length();
        int wordCount = content.replaceAll("<[^>]+>", "").trim().length();
        if (kb == null) {
            kb = new GeoKnowledgeBaseDO();
            kb.setName(project.getName());
            kb.setDescription(StrUtil.nullToEmpty(project.getDescription()));
            kb.setContent(content);
            kb.setFileType("markdown");
            kb.setSourceName(project.getName());
            kb.setSourceType("enterprise_knowledge");
            kb.setReviewStatus("reviewed");
            kb.setRiskLevel("low");
            kb.setCharacterCount(charCount);
            kb.setWordCount(wordCount);
            kb.setChunkCount(0);
            kb.setVectorizedChunkCount(0);
            // 仅首次创建知识库时写入监测项目绑定；再次发布不改已有绑定
            kb.setAimonitorProjectId(reqVO.getAimonitorProjectId());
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

        // 发布不写修改记录（非内容改动）；仅把对应已有修订标为「已发布到知识库」
        if (revisionMapper != null) {
            revisionMapper.clearPublishedFlag(project.getId());
            GeoEnterpriseKnowledgeRevisionDO toMark = fromRevision;
            if (toMark == null) {
                toMark = findLatestRevisionMatchingContent(project.getId(), content);
            }
            if (toMark != null) {
                GeoEnterpriseKnowledgeRevisionDO mark = new GeoEnterpriseKnowledgeRevisionDO();
                mark.setId(toMark.getId());
                mark.setPublishedToLibrary(true);
                revisionMapper.updateById(mark);
            }
        }

        // 发布不改草稿最新正文，只更新状态 / 正式库绑定 / 修订「已发布」标签
        project.setStatus("published");
        project.setPublishedKnowledgeBaseId(kb.getId());
        project.setErrorMessage("");
        mapper.updateById(project);

        GeoEnterpriseKnowledgePublishRespVO resp = new GeoEnterpriseKnowledgePublishRespVO();
        resp.setKnowledgeBaseId(kb.getId());
        resp.setChunkCount(localChunkCount);
        resp.setChunkError("");
        resp.setOverwritten(overwritten);
        resp.setReboundAfterMissing(reboundAfterMissing);
        return resp;
    }

    private void insertRevision(Long projectId, String source, String summary,
                                String content, boolean publishedToLibrary) {
        if (revisionMapper == null || projectId == null) {
            return;
        }
        GeoEnterpriseKnowledgeRevisionDO rev = new GeoEnterpriseKnowledgeRevisionDO();
        rev.setProjectId(projectId);
        rev.setSource(source);
        rev.setSummary(StrUtil.maxLength(StrUtil.nullToEmpty(summary), 80));
        rev.setContent(StrUtil.nullToEmpty(content));
        rev.setPublishedToLibrary(publishedToLibrary);
        revisionMapper.insert(rev);
    }

    /** 按正文匹配最近一条修订（用于发布时打标，不新建 publish 修订） */
    private GeoEnterpriseKnowledgeRevisionDO findLatestRevisionMatchingContent(Long projectId, String content) {
        if (revisionMapper == null || projectId == null) {
            return null;
        }
        String normalized = StrUtil.nullToEmpty(content);
        for (GeoEnterpriseKnowledgeRevisionDO rev : revisionMapper.selectListByProjectId(projectId)) {
            if (StrUtil.equals(normalized, StrUtil.nullToEmpty(rev.getContent()))) {
                return rev;
            }
        }
        return null;
    }

    private GeoEnterpriseKnowledgeRevisionDO requireRevision(Long projectId, Long revisionId) {
        if (revisionMapper == null || revisionId == null) {
            throw exception(ENTERPRISE_KNOWLEDGE_REVISION_NOT_EXISTS);
        }
        GeoEnterpriseKnowledgeRevisionDO target = revisionMapper.selectById(revisionId);
        if (target == null || !projectId.equals(target.getProjectId())) {
            throw exception(ENTERPRISE_KNOWLEDGE_REVISION_NOT_EXISTS);
        }
        return target;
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

    private static String detectSourceFileType(String filename) {
        String lower = StrUtil.nullToEmpty(filename).toLowerCase();
        if (lower.endsWith(".md") || lower.endsWith(".markdown")) {
            return "markdown";
        }
        if (lower.endsWith(".pdf")) {
            return "pdf";
        }
        if (lower.endsWith(".docx") || lower.endsWith(".doc")) {
            return "docx";
        }
        if (lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp")) {
            return "image";
        }
        return "text";
    }

    private static boolean isTextLikeFilename(String filename) {
        String lower = StrUtil.nullToEmpty(filename).toLowerCase();
        return lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".markdown");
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
