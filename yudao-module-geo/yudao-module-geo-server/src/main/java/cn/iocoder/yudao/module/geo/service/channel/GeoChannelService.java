package cn.iocoder.yudao.module.geo.service.channel;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.geo.controller.admin.channel.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoChannelDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoPublishPlatformDO;

import java.util.List;

public interface GeoChannelService {

    Long createChannel(GeoChannelSaveReqVO createReqVO);

    void updateChannel(GeoChannelSaveReqVO updateReqVO);

    void updateStatus(GeoChannelStatusReqVO reqVO);

    void deleteChannel(Long id);

    void deleteChannelList(List<Long> ids);

    GeoChannelDO getChannel(Long id);

    GeoChannelRespVO getChannelResp(Long id);

    PageResult<GeoChannelRespVO> getChannelPage(GeoChannelPageReqVO pageReqVO);

    /** 内置平台 + 自定义源混合分页列表 */
    PageResult<GeoChannelUnifiedRespVO> getUnifiedPage(GeoChannelUnifiedPageReqVO pageReqVO);

    List<GeoPublishPlatformDO> getPlatformList(GeoPublishPlatformListReqVO reqVO);

    GeoChannelSummaryRespVO getSummary();

}
