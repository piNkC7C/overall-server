package cn.iocoder.yudao.module.geo.service.keyword;

import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleConfirmRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitlePreviewRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoAiTitleQuestionOptionRespVO;

import java.util.List;

/**
 * GEO AI 批量生成标题 Service 接口。
 */
public interface GeoAiTitleService {

    /**
     * 获取可选的来源问题列表（用于关联常见项目问题）。
     */
    List<GeoAiTitleQuestionOptionRespVO> getQuestionOptions(Long libraryId);

    /**
     * 调用算法预览生成 AI 标题。
     */
    GeoAiTitlePreviewRespVO preview(GeoAiTitlePreviewReqVO reqVO);

    /**
     * 确认将选中的候选标题写入新标题库或追加到已有标题库。
     */
    GeoAiTitleConfirmRespVO confirm(GeoAiTitleConfirmReqVO reqVO);

}
