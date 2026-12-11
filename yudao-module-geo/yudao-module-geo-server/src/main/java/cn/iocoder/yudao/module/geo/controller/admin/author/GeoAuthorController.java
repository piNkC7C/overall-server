package cn.iocoder.yudao.module.geo.controller.admin.author;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.service.author.GeoAuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - GEO 作者")
@RestController
@RequestMapping("/geo/author")
@Validated
public class GeoAuthorController {

    @Resource
    private GeoAuthorService service;
    @Resource
    private GeoArticleMapper articleMapper;

    @PostMapping("/create")
    @Operation(summary = "创建GEO 作者")
    @PreAuthorize("@ss.hasPermission('geo:author:create')")
    public CommonResult<Long> create(@Valid @RequestBody GeoAuthorSaveReqVO createReqVO) {
        return success(service.create(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新GEO 作者")
    @PreAuthorize("@ss.hasPermission('geo:author:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody GeoAuthorSaveReqVO updateReqVO) {
        service.update(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除GEO 作者")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:author:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.delete(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得GEO 作者")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoAuthorRespVO> get(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(service.get(id), GeoAuthorRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得GEO 作者分页")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<PageResult<GeoAuthorRespVO>> getPage(@Valid GeoAuthorPageReqVO pageReqVO) {
        PageResult<GeoAuthorDO> pageResult = service.getPage(pageReqVO);
        PageResult<GeoAuthorRespVO> resp = BeanUtils.toBean(pageResult, GeoAuthorRespVO.class);
        List<Long> authorIds = resp.getList().stream().map(GeoAuthorRespVO::getId).toList();
        Map<Long, Long> counts = articleMapper.selectActiveByAuthorIds(authorIds).stream()
                .filter(a -> a.getAuthorId() != null)
                .collect(Collectors.groupingBy(GeoArticleDO::getAuthorId, Collectors.counting()));
        resp.getList().forEach(vo -> vo.setArticleCount(counts.getOrDefault(vo.getId(), 0L)));
        return success(resp);
    }

    @GetMapping("/summary")
    @Operation(summary = "获得GEO 作者汇总统计")
    @PreAuthorize("@ss.hasPermission('geo:material:query')")
    public CommonResult<GeoAuthorSummaryRespVO> getSummary() {
        return success(service.getSummary());
    }

}
