package cn.iocoder.yudao.module.geo.service.enterpriseknowledge;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgePageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.enterpriseknowledge.vo.GeoEnterpriseKnowledgeSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.enterpriseknowledge.GeoEnterpriseKnowledgeDO;

import java.util.List;

public interface GeoEnterpriseKnowledgeService {

    Long create(GeoEnterpriseKnowledgeSaveReqVO createReqVO);

    void update(GeoEnterpriseKnowledgeSaveReqVO updateReqVO);

    void delete(Long id);

    GeoEnterpriseKnowledgeDO get(Long id);

    PageResult<GeoEnterpriseKnowledgeDO> getPage(GeoEnterpriseKnowledgePageReqVO pageReqVO);

    /** 将草稿发布为知识库 */
    Long publish(Long id);

}
