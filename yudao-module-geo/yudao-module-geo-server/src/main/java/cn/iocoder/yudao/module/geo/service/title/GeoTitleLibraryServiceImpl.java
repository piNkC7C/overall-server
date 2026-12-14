package cn.iocoder.yudao.module.geo.service.title;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aimonitor.api.project.AimonitorProjectApi;
import cn.iocoder.yudao.module.aimonitor.api.project.dto.AimonitorProjectSimpleDTO;
import cn.iocoder.yudao.module.geo.controller.admin.keyword.vo.GeoProjectOptionRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibraryRespVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.title.vo.GeoTitleLibrarySummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.keyword.GeoKeywordLibraryDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.title.GeoTitleLibraryDO;
import cn.iocoder.yudao.module.geo.dal.mysql.keyword.GeoKeywordLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleLibraryMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.title.GeoTitleMapper;
import cn.iocoder.yudao.module.geo.service.urlimport.GeoUrlImportBindSupport;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.TITLE_LIBRARY_NOT_EXISTS;

@Service
@Validated
public class GeoTitleLibraryServiceImpl implements GeoTitleLibraryService {

    @Resource
    private GeoTitleLibraryMapper mapper;
    @Resource
    private GeoTitleMapper titleMapper;
    @Resource
    private GeoKeywordLibraryMapper keywordLibraryMapper;
    @Resource
    private GeoUrlImportBindSupport urlImportBindSupport;
    @Resource
    private AimonitorProjectApi aimonitorProjectApi;

    @Override
    public Long create(GeoTitleLibrarySaveReqVO createReqVO) {
        GeoTitleLibraryDO obj = BeanUtils.toBean(createReqVO, GeoTitleLibraryDO.class);
        if (obj.getTitleCount() == null) {
            obj.setTitleCount(0);
        }
        if (obj.getDescription() == null) {
            obj.setDescription("");
        }
        if (StrUtil.isBlank(obj.getSource())) {
            obj.setSource("manual");
        }
        if (obj.getIsAiGenerated() == null) {
            obj.setIsAiGenerated(false);
        }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoTitleLibrarySaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        // 显式更新基础信息与绑定项目（允许清空为 null），保留原有 titleCount / keywordLibraryId / isAiGenerated
        mapper.update(null, new LambdaUpdateWrapper<GeoTitleLibraryDO>()
                .eq(GeoTitleLibraryDO::getId, updateReqVO.getId())
                .set(GeoTitleLibraryDO::getName, StrUtil.trim(updateReqVO.getName()))
                .set(GeoTitleLibraryDO::getDescription, StrUtil.nullToEmpty(updateReqVO.getDescription()))
                .set(GeoTitleLibraryDO::getAimonitorProjectId, updateReqVO.getAimonitorProjectId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        validateExists(id);
        if (urlImportBindSupport != null) {
            urlImportBindSupport.clearTitleLibraryId(id);
        }
        titleMapper.delete(new LambdaQueryWrapperX<GeoTitleDO>().eq(GeoTitleDO::getLibraryId, id));
        mapper.deleteById(id);
    }

    @Override
    public GeoTitleLibraryDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public GeoTitleLibraryRespVO getResp(Long id) {
        GeoTitleLibraryDO obj = validateExists(id);
        GeoTitleLibraryRespVO vo = BeanUtils.toBean(obj, GeoTitleLibraryRespVO.class);
        vo.setSource(StrUtil.blankToDefault(vo.getSource(), "manual"));
        vo.setTaskReferenceCount(0);
        Long aiCount = titleMapper.selectCount(new LambdaQueryWrapperX<GeoTitleDO>()
                .eq(GeoTitleDO::getLibraryId, id)
                .eq(GeoTitleDO::getIsAiGenerated, true));
        vo.setAiTitleCount(aiCount == null ? 0 : aiCount.intValue());
        Long questionCount = titleMapper.selectCount(new LambdaQueryWrapperX<GeoTitleDO>()
                .eq(GeoTitleDO::getLibraryId, id)
                .eq(GeoTitleDO::getTemplateType, GeoTitleDO.TEMPLATE_TYPE_COMMON_QUESTION));
        vo.setQuestionTitleCount(questionCount == null ? 0 : questionCount.intValue());
        if (obj.getAimonitorProjectId() != null) {
            Map<Long, AimonitorProjectSimpleDTO> map = aimonitorProjectApi.getProjectMap(
                    Collections.singleton(obj.getAimonitorProjectId()));
            vo.setAimonitorProjectName(resolveProjectName(map.get(obj.getAimonitorProjectId())));
        }
        if (obj.getKeywordLibraryId() != null) {
            GeoKeywordLibraryDO kwLib = keywordLibraryMapper.selectById(obj.getKeywordLibraryId());
            if (kwLib != null) {
                vo.setKeywordLibraryName(kwLib.getName());
            }
        }
        return vo;
    }

    @Override
    public PageResult<GeoTitleLibraryDO> getPage(GeoTitleLibraryPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<GeoTitleLibraryRespVO> getRespPage(GeoTitleLibraryPageReqVO pageReqVO) {
        PageResult<GeoTitleLibraryDO> pageResult = mapper.selectPage(pageReqVO);
        PageResult<GeoTitleLibraryRespVO> respPage = BeanUtils.toBean(pageResult, GeoTitleLibraryRespVO.class);
        if (CollUtil.isEmpty(respPage.getList())) {
            return respPage;
        }
        List<Long> libIds = respPage.getList().stream()
                .map(GeoTitleLibraryRespVO::getId)
                .filter(Objects::nonNull)
                .toList();
        // 批量统计每个库的 AI 生成标题数（一次查询）
        Map<Long, Integer> aiCountMap = new HashMap<>();
        if (CollUtil.isNotEmpty(libIds)) {
            List<GeoTitleDO> aiRows = titleMapper.selectList(new LambdaQueryWrapperX<GeoTitleDO>()
                    .select(GeoTitleDO::getLibraryId)
                    .in(GeoTitleDO::getLibraryId, libIds)
                    .eq(GeoTitleDO::getIsAiGenerated, true));
            for (GeoTitleDO row : aiRows) {
                aiCountMap.merge(row.getLibraryId(), 1, Integer::sum);
            }
        }

        Set<Long> projectIds = respPage.getList().stream()
                .map(GeoTitleLibraryRespVO::getAimonitorProjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, AimonitorProjectSimpleDTO> projectMap = CollUtil.isNotEmpty(projectIds)
                ? aimonitorProjectApi.getProjectMap(projectIds)
                : Collections.emptyMap();

        for (GeoTitleLibraryRespVO item : respPage.getList()) {
            item.setSource(StrUtil.blankToDefault(item.getSource(), "manual"));
            item.setAiTitleCount(aiCountMap.getOrDefault(item.getId(), 0));
            item.setTaskReferenceCount(0);
            if (item.getAimonitorProjectId() != null) {
                item.setAimonitorProjectName(resolveProjectName(projectMap.get(item.getAimonitorProjectId())));
            }
        }
        return respPage;
    }

    @Override
    public GeoTitleLibrarySummaryRespVO getSummary(Long aimonitorProjectId, String name) {
        List<GeoTitleLibraryDO> libs = mapper.selectListByFilter(aimonitorProjectId, name);
        long totalLibraries = libs.size();
        long linkedProjectCount = libs.stream()
                .filter(lib -> lib.getAimonitorProjectId() != null)
                .count();
        long totalTitles = 0L;
        long aiTitles = 0L;
        if (!libs.isEmpty()) {
            List<Long> libIds = libs.stream().map(GeoTitleLibraryDO::getId).toList();
            Long count = titleMapper.selectCount(new LambdaQueryWrapperX<GeoTitleDO>()
                    .in(GeoTitleDO::getLibraryId, libIds));
            totalTitles = count != null ? count : 0L;
            Long aiCount = titleMapper.selectCount(new LambdaQueryWrapperX<GeoTitleDO>()
                    .in(GeoTitleDO::getLibraryId, libIds)
                    .eq(GeoTitleDO::getIsAiGenerated, true));
            aiTitles = aiCount != null ? aiCount : 0L;
        }
        GeoTitleLibrarySummaryRespVO summary = new GeoTitleLibrarySummaryRespVO();
        summary.setTotalLibraries(totalLibraries);
        summary.setTotalTitles(totalTitles);
        summary.setAiTitles(aiTitles);
        summary.setLinkedProjectCount(linkedProjectCount);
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

    private GeoTitleLibraryDO validateExists(Long id) {
        if (id == null) {
            throw exception(TITLE_LIBRARY_NOT_EXISTS);
        }
        GeoTitleLibraryDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(TITLE_LIBRARY_NOT_EXISTS);
        }
        return obj;
    }

}
