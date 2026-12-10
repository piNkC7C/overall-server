package cn.iocoder.yudao.module.geo.controller.admin.keyword;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleQuestionOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseGroupSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionTemplateRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionTemplateSaveReqVO;
import cn.iocoder.yudao.module.geo.service.keyword.GeoAiTitleService;
import cn.iocoder.yudao.module.geo.service.keyword.GeoKeywordLibraryService;
import cn.iocoder.yudao.module.geo.service.keyword.GeoProjectQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 关键词库")
@RestController
@RequestMapping("/geo/keyword-library")
@Validated
public class GeoKeywordLibraryController {

    @Resource
    private GeoKeywordLibraryService service;
    @Resource
    private GeoProjectQuestionService projectQuestionService;
    @Resource
    private GeoAiTitleService aiTitleService;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 关键词库")
    @PreAuthorize("@ss.hasPermission('geo:keyword:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoKeywordLibrarySaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 关键词库")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoKeywordLibrarySaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 关键词库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 关键词库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKeywordLibraryRespVO> get(@RequestParam("id") Long id) {
        return success(service.getResp(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 关键词库分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoKeywordLibraryRespVO>> getPage(@Valid GeoKeywordLibraryPageReqVO pageReqVO) {
        return success(service.getRespPage(pageReqVO));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得GEO 关键词库指标汇总")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoKeywordLibrarySummaryRespVO> getSummary(
            @RequestParam(value = "aimonitorProjectId", required = false) Long aimonitorProjectId,
            @RequestParam(value = "name", required = false) String name) {
        return success(service.getSummary(aimonitorProjectId, name));
    }

    @GetMapping("/project-options")
    @Operation(summary = "远程搜索可绑定的 GEO 项目（AI 监测项目）")
    @Parameter(name = "keyword", description = "搜索关键词（项目名/品牌名）")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<List<GeoProjectOptionRespVO>> getProjectOptions(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return success(service.getProjectOptions(keyword));
    }

    @GetMapping("/question-templates")
    @Operation(summary = "获得项目问题模板列表（内置 + 自定义）")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<List<GeoQuestionTemplateRespVO>> getQuestionTemplates() {
        return success(projectQuestionService.getTemplates());
    }

    @PostMapping("/question-templates/create")
    @Operation(summary = "创建租户自定义项目问题模板")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Long> createQuestionTemplate(@Valid @RequestBody GeoQuestionTemplateSaveReqVO reqVO) {
        return success(projectQuestionService.createTemplate(reqVO));
    }

    @PutMapping("/question-templates/update")
    @Operation(summary = "修改租户自定义项目问题模板")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> updateQuestionTemplate(@Valid @RequestBody GeoQuestionTemplateSaveReqVO reqVO) {
        projectQuestionService.updateTemplate(reqVO);
        return success(true);
    }

    @DeleteMapping("/question-templates/delete")
    @Operation(summary = "删除租户自定义项目问题模板")
    @Parameter(name = "id", description = "模板编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> deleteQuestionTemplate(@RequestParam("id") Long id) {
        projectQuestionService.deleteTemplate(id);
        return success(true);
    }

    @GetMapping("/question-phrases")
    @Operation(summary = "获得租户项目问题组合词组列表")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<List<GeoQuestionPhraseRespVO>> getQuestionPhrases() {
        return success(projectQuestionService.getPhrases());
    }

    @PostMapping("/question-phrases/create")
    @Operation(summary = "创建租户项目问题组合词组")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Long> createQuestionPhrase(@Valid @RequestBody GeoQuestionPhraseSaveReqVO reqVO) {
        return success(projectQuestionService.createPhrase(reqVO));
    }

    @PutMapping("/question-phrases/update")
    @Operation(summary = "修改租户项目问题组合词组")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> updateQuestionPhrase(@Valid @RequestBody GeoQuestionPhraseSaveReqVO reqVO) {
        projectQuestionService.updatePhrase(reqVO);
        return success(true);
    }

    @DeleteMapping("/question-phrases/delete")
    @Operation(summary = "删除租户项目问题组合词组")
    @Parameter(name = "id", description = "词组编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> deleteQuestionPhrase(@RequestParam("id") Long id) {
        projectQuestionService.deletePhrase(id);
        return success(true);
    }

    @PostMapping("/question-phrases/save-group")
    @Operation(summary = "按变量名整组保存变量值（分号分隔）")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> saveQuestionPhraseGroup(@Valid @RequestBody GeoQuestionPhraseGroupSaveReqVO reqVO) {
        projectQuestionService.savePhraseGroup(reqVO);
        return success(true);
    }

    @DeleteMapping("/question-phrases/delete-group")
    @Operation(summary = "按变量名整组删除变量值")
    @Parameter(name = "type", description = "变量名", required = true)
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<Boolean> deleteQuestionPhraseGroup(@RequestParam("type") String type) {
        projectQuestionService.deletePhraseGroup(type);
        return success(true);
    }

    @PostMapping("/preview-questions")
    @Operation(summary = "预览生成的项目问题（不写库）")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoProjectQuestionPreviewRespVO> previewQuestions(
            @Valid @RequestBody GeoProjectQuestionPreviewReqVO reqVO) {
        return success(projectQuestionService.preview(reqVO));
    }

    @PostMapping("/confirm-questions")
    @Operation(summary = "确认写入项目问题并新建标题库")
    @PreAuthorize("@ss.hasPermission('geo:title:create')")
    public CommonResult<GeoProjectQuestionConfirmRespVO> confirmQuestions(
            @Valid @RequestBody GeoProjectQuestionConfirmReqVO reqVO) {
        return success(projectQuestionService.confirm(reqVO));
    }

    @GetMapping("/ai-title-question-options")
    @Operation(summary = "获得 AI 生成标题可选关联的来源问题列表")
    @Parameter(name = "libraryId", description = "源关键词库编号")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<List<GeoAiTitleQuestionOptionRespVO>> getAiTitleQuestionOptions(
            @RequestParam(value = "libraryId", required = false) Long libraryId) {
        return success(aiTitleService.getQuestionOptions(libraryId));
    }

    @PostMapping("/preview-ai-titles")
    @Operation(summary = "调用算法预览 AI 生成标题（不写库）")
    @PreAuthorize("@ss.hasPermission('geo:keyword:update')")
    public CommonResult<GeoAiTitlePreviewRespVO> previewAiTitles(
            @Valid @RequestBody GeoAiTitlePreviewReqVO reqVO) {
        return success(aiTitleService.preview(reqVO));
    }

    @PostMapping("/confirm-ai-titles")
    @Operation(summary = "确认将 AI 生成标题写入新标题库或追加到已有标题库")
    @PreAuthorize("@ss.hasPermission('geo:title:create')")
    public CommonResult<GeoAiTitleConfirmRespVO> confirmAiTitles(
            @Valid @RequestBody GeoAiTitleConfirmReqVO reqVO) {
        return success(aiTitleService.confirm(reqVO));
    }

}
