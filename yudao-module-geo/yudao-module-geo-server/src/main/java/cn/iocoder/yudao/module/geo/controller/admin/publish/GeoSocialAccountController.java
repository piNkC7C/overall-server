package cn.iocoder.yudao.module.geo.controller.admin.publish;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.GeoSocialAccountRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.publish.vo.GeoSocialAccountSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.channel.GeoPublishPlatformDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.publish.GeoSocialAccountDO;
import cn.iocoder.yudao.module.geo.dal.mysql.channel.GeoPublishPlatformMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.publish.GeoSocialAccountMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.PUBLISH_JOB_TARGET_INVALID;

@Tag(name = "管理后台 - GEO 社媒账号壳")
@RestController
@RequestMapping("/geo/social-account")
@Validated
public class GeoSocialAccountController {

    @Resource
    private GeoSocialAccountMapper socialAccountMapper;
    @Resource
    private GeoPublishPlatformMapper platformMapper;

    @GetMapping("/list")
    @Operation(summary = "社媒账号列表")
    @PreAuthorize("@ss.hasPermission('geo:social-account:query') or @ss.hasPermission('geo:publish-job:query') or @ss.hasPermission('geo:task:query') or @ss.hasPermission('geo:article:query')")
    public CommonResult<List<GeoSocialAccountRespVO>> list(@RequestParam(value = "platformCode", required = false) String platformCode) {
        List<GeoSocialAccountDO> rows = socialAccountMapper.selectListByPlatform(platformCode);
        return success(BeanUtils.toBean(rows, GeoSocialAccountRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "创建社媒账号（联调壳）")
    @PreAuthorize("@ss.hasPermission('geo:social-account:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoSocialAccountSaveReqVO reqVO) {
        GeoPublishPlatformDO platform = platformMapper.selectOne(GeoPublishPlatformDO::getCode, reqVO.getPlatformCode().trim());
        if (platform == null || !Boolean.TRUE.equals(platform.getAccountConfigurable())) {
            throw exception(PUBLISH_JOB_TARGET_INVALID);
        }
        GeoSocialAccountDO row = new GeoSocialAccountDO();
        row.setPlatformCode(reqVO.getPlatformCode().trim());
        row.setName(reqVO.getName().trim());
        row.setStatus("active");
        socialAccountMapper.insert(row);
        return success(row.getId());
    }
}
