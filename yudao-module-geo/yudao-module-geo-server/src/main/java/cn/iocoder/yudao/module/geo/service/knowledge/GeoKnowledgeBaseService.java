package cn.iocoder.yudao.module.geo.service.knowledge;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBasePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.knowledge.vo.GeoKnowledgeBaseSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.knowledge.GeoKnowledgeBaseDO;

public interface GeoKnowledgeBaseService {

    Long create(GeoKnowledgeBaseSaveReqVO createReqVO);

    void update(GeoKnowledgeBaseSaveReqVO updateReqVO);

    void delete(Long id);

    GeoKnowledgeBaseDO get(Long id);

    PageResult<GeoKnowledgeBaseDO> getPage(GeoKnowledgeBasePageReqVO pageReqVO);

    /** 按规则切片；若有 embedding 模型则尽力向量化 */
    void refreshChunks(Long id);

}
