package cn.iocoder.yudao.module.geo.controller.admin.channel;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.channel.vo.*;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoPublishPlatformDO;
import cn.iocoder.yudao.module.geo.service.channel.GeoChannelService;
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

@Tag(name = "管理后台 - GEO 发布源")
@RestController
@RequestMapping("/geo/channel")
@Validated
public class GeoChannelController {

    @Resource
    private GeoChannelService channelService;

    @PostMapping("/create")
    @Operation(summary = "创建自定义发布源")
    @PreAuthorize("@ss.hasPermission('geo:channel:create')")
    public CommonResult<Long> createChannel(@Valid @RequestBody GeoChannelSaveReqVO createReqVO) {
        return success(channelService.createChannel(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新自定义发布源")
    @PreAuthorize("@ss.hasPermission('geo:channel:update')")
    public CommonResult<Boolean> updateChannel(@Valid @RequestBody GeoChannelSaveReqVO updateReqVO) {
        channelService.updateChannel(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "启停自定义发布源")
    @PreAuthorize("@ss.hasPermission('geo:channel:update')")
    public CommonResult<Boolean> updateStatus(@Valid @RequestBody GeoChannelStatusReqVO reqVO) {
        channelService.updateStatus(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自定义发布源")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:channel:delete')")
    public CommonResult<Boolean> deleteChannel(@RequestParam("id") Long id) {
        channelService.deleteChannel(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除自定义发布源")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('geo:channel:delete')")
    public CommonResult<Boolean> deleteChannelList(@RequestParam("ids") List<Long> ids) {
        channelService.deleteChannelList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得自定义发布源")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:channel:query')")
    public CommonResult<GeoChannelRespVO> getChannel(@RequestParam("id") Long id) {
        return success(channelService.getChannelResp(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得自定义发布源分页")
    @PreAuthorize("@ss.hasPermission('geo:channel:query')")
    public CommonResult<PageResult<GeoChannelRespVO>> getChannelPage(@Valid GeoChannelPageReqVO pageReqVO) {
        return success(channelService.getChannelPage(pageReqVO));
    }

    @GetMapping("/unified-page")
    @Operation(summary = "获得发布源混合列表分页（内置平台 + 自定义）")
    @PreAuthorize("@ss.hasPermission('geo:channel:query')")
    public CommonResult<PageResult<GeoChannelUnifiedRespVO>> getUnifiedPage(
            @Valid GeoChannelUnifiedPageReqVO pageReqVO) {
        return success(channelService.getUnifiedPage(pageReqVO));
    }

    @GetMapping("/platform/list")
    @Operation(summary = "获得内置社媒发布平台列表")
    @PreAuthorize("@ss.hasPermission('geo:channel:query')")
    public CommonResult<List<GeoPublishPlatformRespVO>> getPlatformList(@Valid GeoPublishPlatformListReqVO reqVO) {
        List<GeoPublishPlatformDO> list = channelService.getPlatformList(reqVO);
        return success(BeanUtils.toBean(list, GeoPublishPlatformRespVO.class));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得发布源汇总统计")
    @PreAuthorize("@ss.hasPermission('geo:channel:query')")
    public CommonResult<GeoChannelSummaryRespVO> getSummary() {
        return success(channelService.getSummary());
    }

}
