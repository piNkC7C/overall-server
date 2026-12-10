package cn.iocoder.yudao.module.geo.service.knowledge;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface GeoKnowledgeBaseService {

    Long create(@Valid GeoKnowledgeBaseSaveReqVO createReqVO);

    /** 上传文档（TXT/MD/DOCX/PDF）和/或手动正文创建知识库 */
    Long uploadCreate(String name, String description, Long aimonitorProjectId,
                      String content, String importAction, List<MultipartFile> files);

    void update(@Valid GeoKnowledgeBaseSaveReqVO updateReqVO);

    void delete(Long id);

    GeoKnowledgeBaseDO get(Long id);

    GeoKnowledgeBaseRespVO getResp(Long id);

    GeoKnowledgeBaseDetailRespVO getDetail(Long id);

    PageResult<GeoKnowledgeBaseDO> getPage(GeoKnowledgeBasePageReqVO pageReqVO);

    PageResult<GeoKnowledgeBaseRespVO> getRespPage(GeoKnowledgeBasePageReqVO pageReqVO);

    GeoKnowledgeBaseSummaryRespVO getSummary(Long aimonitorProjectId, String name);

    GeoKnowledgeBaseRefreshRespVO refreshChunks(Long id);

    GeoKnowledgeBaseRetrieveRespVO retrieve(@Valid GeoKnowledgeBaseRetrieveReqVO reqVO);

    List<GeoProjectOptionRespVO> getProjectOptions(String keyword);

}
