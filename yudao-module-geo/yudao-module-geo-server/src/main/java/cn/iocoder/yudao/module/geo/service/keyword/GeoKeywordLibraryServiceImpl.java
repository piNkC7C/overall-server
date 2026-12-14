package cn.iocoder.yudao.module.geo.service.keyword;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aimonitor.api.project.AimonitorProjectApi;
import cn.iocoder.yudao.module.aimonitor.api.project.dto.AimonitorProjectSimpleDTO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoKeywordLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportBindSupport;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.KEYWORD_LIBRARY_NOT_EXISTS;

@Service
@Validated
public class GeoKeywordLibraryServiceImpl implements GeoKeywordLibraryService {

    @Resource
    private GeoKeywordLibraryMapper mapper;
    @Resource
    private GeoKeywordMapper keywordMapper;
    @Resource
    private GeoTitleLibraryMapper titleLibraryMapper;
    @Resource
    private GeoUrlImportBindSupport urlImportBindSupport;
    @Resource
    private AimonitorProjectApi aimonitorProjectApi;

    @Override
    public Long create(GeoKeywordLibrarySaveReqVO createReqVO) {
        GeoKeywordLibraryDO obj = BeanUtils.toBean(createReqVO, GeoKeywordLibraryDO.class);
        if (obj.getKeywordCount() == null) {
            obj.setKeywordCount(0);
        }
        if (obj.getDescription() == null) {
            obj.setDescription("");
        }
        if (StrUtil.isBlank(obj.getSource())) {
            obj.setSource("manual");
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoKeywordLibrarySaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        // 显式更新基础信息与绑定项目（允许清空为 null），保留原有 keywordCount
        mapper.update(null, new LambdaUpdateWrapper<GeoKeywordLibraryDO>()
                .eq(GeoKeywordLibraryDO::getId, updateReqVO.getId())
                .set(GeoKeywordLibraryDO::getName, StrUtil.trim(updateReqVO.getName()))
                .set(GeoKeywordLibraryDO::getDescription, StrUtil.nullToEmpty(updateReqVO.getDescription()))
                .set(GeoKeywordLibraryDO::getAimonitorProjectId, updateReqVO.getAimonitorProjectId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        // 删库解绑：AI 采集指针 + 标题库上的 keyword_library_id
        if (urlImportBindSupport != null) {
            urlImportBindSupport.clearKeywordLibraryId(id);
        }
        titleLibraryMapper.update(null, new LambdaUpdateWrapper<GeoTitleLibraryDO>()
                .eq(GeoTitleLibraryDO::getKeywordLibraryId, id)
                .set(GeoTitleLibraryDO::getKeywordLibraryId, null));
        keywordMapper.delete(new LambdaQueryWrapperX<GeoKeywordDO>().eq(GeoKeywordDO::getLibraryId, id));
        mapper.deleteById(id);
    }

    @Override
    public GeoKeywordLibraryDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public GeoKeywordLibraryRespVO getResp(Long id) {
        GeoKeywordLibraryDO obj = validateExists(id);
        GeoKeywordLibraryRespVO vo = BeanUtils.toBean(obj, GeoKeywordLibraryRespVO.class);
        vo.setSource(StrUtil.blankToDefault(vo.getSource(), "manual"));
        vo.setTaskReferenceCount(0);
        vo.setUsageCount(0);
        Long titleLibCount = titleLibraryMapper.selectCount(GeoTitleLibraryDO::getKeywordLibraryId, id);
        vo.setTitleLibraryCount(titleLibCount == null ? 0 : titleLibCount.intValue());
        if (obj.getAimonitorProjectId() != null) {
            Map<Long, AimonitorProjectSimpleDTO> map = aimonitorProjectApi.getProjectMap(
                    Collections.singleton(obj.getAimonitorProjectId()));
            vo.setAimonitorProjectName(resolveProjectName(map.get(obj.getAimonitorProjectId())));
        }
        return vo;
    }

    @Override
    public PageResult<GeoKeywordLibraryDO> getPage(GeoKeywordLibraryPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<GeoKeywordLibraryRespVO> getRespPage(GeoKeywordLibraryPageReqVO pageReqVO) {
        PageResult<GeoKeywordLibraryDO> pageResult = mapper.selectPage(pageReqVO);
        PageResult<GeoKeywordLibraryRespVO> respPage = BeanUtils.toBean(pageResult, GeoKeywordLibraryRespVO.class);
        if (CollUtil.isEmpty(respPage.getList())) {
            return respPage;
        }
        Set<Long> projectIds = respPage.getList().stream()
                .map(GeoKeywordLibraryRespVO::getAimonitorProjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(projectIds)) {
            Map<Long, AimonitorProjectSimpleDTO> projectMap = aimonitorProjectApi.getProjectMap(projectIds);
            for (GeoKeywordLibraryRespVO item : respPage.getList()) {
                item.setSource(StrUtil.blankToDefault(item.getSource(), "manual"));
                item.setTaskReferenceCount(0);
                if (item.getAimonitorProjectId() != null) {
                    item.setAimonitorProjectName(resolveProjectName(projectMap.get(item.getAimonitorProjectId())));
                }
            }
        } else {
            for (GeoKeywordLibraryRespVO item : respPage.getList()) {
                item.setSource(StrUtil.blankToDefault(item.getSource(), "manual"));
                item.setTaskReferenceCount(0);
            }
        }
        return respPage;
    }

    @Override
    public GeoKeywordLibrarySummaryRespVO getSummary(Long aimonitorProjectId, String name) {
        List<GeoKeywordLibraryDO> libs = mapper.selectListByFilter(aimonitorProjectId, name);
        long totalLibraries = libs.size();
        long linkedProjectCount = libs.stream()
                .filter(lib -> lib.getAimonitorProjectId() != null)
                .count();
        long totalKeywords = 0L;
        if (!libs.isEmpty()) {
            List<Long> libIds = libs.stream().map(GeoKeywordLibraryDO::getId).toList();
            Long kwCount = keywordMapper.selectCount(new LambdaQueryWrapperX<GeoKeywordDO>()
                    .in(GeoKeywordDO::getLibraryId, libIds));
            totalKeywords = kwCount != null ? kwCount : 0L;
        }
        double avgKeywords = totalLibraries > 0
                ? Math.round((totalKeywords * 10.0) / totalLibraries) / 10.0
                : 0.0;

        GeoKeywordLibrarySummaryRespVO summary = new GeoKeywordLibrarySummaryRespVO();
        summary.setTotalLibraries(totalLibraries);
        summary.setTotalKeywords(totalKeywords);
        summary.setLinkedProjectCount(linkedProjectCount);
        summary.setAvgKeywords(avgKeywords);
        return summary;
    }

    @Override
    public List<GeoProjectOptionRespVO> getProjectOptions(String keyword) {
        List<AimonitorProjectSimpleDTO> list = aimonitorProjectApi.searchUserProjects(getLoginUserId(), keyword, 20);
        return list.stream().map(dto -> {
            GeoProjectOptionRespVO vo = new GeoProjectOptionRespVO();
            vo.setId(dto.getId());
            vo.setName(resolveProjectName(dto));
            vo.setBrandName(dto.getBrandName());
            return vo;
        }).toList();
    }

    private String resolveProjectName(AimonitorProjectSimpleDTO dto) {
        if (dto == null) {
            return null;
        }
        return StrUtil.blankToDefault(dto.getName(), dto.getBrandName());
    }

    private GeoKeywordLibraryDO validateExists(Long id) {
        if (id == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }
        GeoKeywordLibraryDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(KEYWORD_LIBRARY_NOT_EXISTS);
        }
        return obj;
    }

}
