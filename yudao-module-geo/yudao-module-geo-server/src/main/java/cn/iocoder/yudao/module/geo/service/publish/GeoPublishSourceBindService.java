package cn.iocoder.yudao.module.geo.service.publish;

import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.GeoPublishTargetVO;

import java.util.List;

public interface GeoPublishSourceBindService {

    List<GeoPublishTargetVO> listByOwner(String ownerType, Long ownerId);

    void replace(String ownerType, Long ownerId, List<GeoPublishTargetVO> sources);

    /** 文章尚无绑定时，从任务复制 */
    void copyTaskBindsToArticleIfEmpty(Long taskId, Long articleId);

    void validateTargets(List<GeoPublishTargetVO> targets);

    String buildTargetLabel(GeoPublishTargetVO target);
}
