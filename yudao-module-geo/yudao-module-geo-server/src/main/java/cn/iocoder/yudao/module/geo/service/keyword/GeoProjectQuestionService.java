package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectQuestionPreviewRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseGroupSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionPhraseSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionTemplateRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoQuestionTemplateSaveReqVO;

import java.util.List;

/**
 * GEO 关键词库 - 生成项目问题 Service
 */
public interface GeoProjectQuestionService {

    /**
     * 获取问题模板列表（内置 + 当前租户自定义）
     */
    List<GeoQuestionTemplateRespVO> getTemplates();

    /**
     * 创建租户自定义问题模板
     */
    Long createTemplate(GeoQuestionTemplateSaveReqVO reqVO);

    /**
     * 修改租户自定义问题模板
     */
    void updateTemplate(GeoQuestionTemplateSaveReqVO reqVO);

    /**
     * 删除租户自定义问题模板
     */
    void deleteTemplate(Long id);

    /**
     * 获取租户组合词组列表
     */
    List<GeoQuestionPhraseRespVO> getPhrases();

    /**
     * 创建租户组合词组
     */
    Long createPhrase(GeoQuestionPhraseSaveReqVO reqVO);

    /**
     * 修改租户组合词组
     */
    void updatePhrase(GeoQuestionPhraseSaveReqVO reqVO);

    /**
     * 删除租户组合词组
     */
    void deletePhrase(Long id);

    /**
     * 按变量名整组保存变量值（支持分号分隔多个值）
     */
    void savePhraseGroup(GeoQuestionPhraseGroupSaveReqVO reqVO);

    /**
     * 按变量名整组删除变量值
     */
    void deletePhraseGroup(String type);

    /**
     * 预览生成的项目问题（不写库）
     */
    GeoProjectQuestionPreviewRespVO preview(GeoProjectQuestionPreviewReqVO reqVO);

    /**
     * 确认入库：新建标题库或追加到已有标题库，写入问题标题
     */
    GeoProjectQuestionConfirmRespVO confirm(GeoProjectQuestionConfirmReqVO reqVO);

}
