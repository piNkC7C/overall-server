package cn.iocoder.yudao.module.geo.service.enterpriseknowledge;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;
import cn.iocoder.yudao.module.geo.service.enterpriseknowledge.algorithm.GeoEnterpriseKnowledgeAlgorithmClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface GeoEnterpriseKnowledgeService {

    Long create(GeoEnterpriseKnowledgeSaveReqVO createReqVO);

    void update(GeoEnterpriseKnowledgeSaveReqVO updateReqVO);

    void delete(Long id);

    GeoEnterpriseKnowledgeDO get(Long id);

    PageResult<GeoEnterpriseKnowledgeDO> getPage(GeoEnterpriseKnowledgePageReqVO pageReqVO);

    /** 将草稿发布为知识库（旧兼容入口） */
    Long publish(Long id);

    /** 统计汇总（总数、准备/生成中、校对中、已发布、失败） */
    GeoEnterpriseKnowledgeSummaryRespVO getSummary();

    /** 上传原始文档和/或补充文本创建资料整理项目（对接 fz-content） */
    Long createProject(String name, String description, String content, Boolean runAsync, List<MultipartFile> files);

    /** 获得项目详情（含原始资料来源、校验结果、修订历史与生成进度） */
    GeoEnterpriseKnowledgeDetailRespVO getDetail(Long id);

    /** 轮询草稿生成状态 */
    GeoEnterpriseKnowledgeStatusRespVO getStatus(Long id);

    /** 自动保存草稿并生成修订记录 */
    GeoEnterpriseKnowledgeAutosaveRespVO autosave(GeoEnterpriseKnowledgeDraftReqVO reqVO);

    /** 合规与结构校验 */
    GeoEnterpriseKnowledgeValidateRespVO validateDraft(GeoEnterpriseKnowledgeDraftReqVO reqVO);

    /** 上传草稿编辑器插图 */
    GeoEnterpriseKnowledgeImageUploadRespVO uploadEditorImage(Long id, MultipartFile image, String alt);

    /** 恢复到历史修订版本 */
    GeoEnterpriseKnowledgeDetailRespVO restoreRevision(GeoEnterpriseKnowledgeRestoreReqVO reqVO);

    /** 发布草稿至正式知识库（同步算法侧与本地知识库切片） */
    GeoEnterpriseKnowledgePublishRespVO publishProject(GeoEnterpriseKnowledgePublishReqVO reqVO);

    /** 代理读取算法侧上传的编辑器图片 */
    GeoEnterpriseKnowledgeAlgorithmClient.BinaryPayload fetchUploadedImage(String relativePath);

}
