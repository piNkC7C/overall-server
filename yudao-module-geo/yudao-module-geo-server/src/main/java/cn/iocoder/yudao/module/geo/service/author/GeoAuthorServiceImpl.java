package cn.iocoder.yudao.module.geo.service.author;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSaveReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.author.vo.GeoAuthorSummaryRespVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.article.GeoArticleDO;
import cn.iocoder.yudao.module.geo.dal.dataobject.author.GeoAuthorDO;
import cn.iocoder.yudao.module.geo.dal.mysql.article.GeoArticleMapper;
import cn.iocoder.yudao.module.geo.dal.mysql.author.GeoAuthorMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.AUTHOR_NOT_EXISTS;

@Service
@Validated
public class GeoAuthorServiceImpl implements GeoAuthorService {

    @Resource
    private GeoAuthorMapper mapper;
    @Resource
    private GeoArticleMapper articleMapper;

    @Override
    public Long create(GeoAuthorSaveReqVO createReqVO) {
        GeoAuthorDO obj = BeanUtils.toBean(createReqVO, GeoAuthorDO.class);
        normalizeFields(obj);
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoAuthorSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoAuthorDO updateObj = BeanUtils.toBean(updateReqVO, GeoAuthorDO.class);
        normalizeFields(updateObj);
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoAuthorDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoAuthorDO> getPage(GeoAuthorPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public GeoAuthorSummaryRespVO getSummary() {
        long totalAuthors = mapper.selectCount();
        List<GeoArticleDO> activeArticles = articleMapper.selectAllActive();
        long signedArticles = activeArticles.stream()
                .filter(a -> a.getAuthorId() != null)
                .count();
        Set<Long> activeAuthorIds = activeArticles.stream()
                .map(GeoArticleDO::getAuthorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        long activeAuthors = activeAuthorIds.size();
        double avgArticles = totalAuthors > 0 ? Math.round((signedArticles * 10.0) / totalAuthors) / 10.0 : 0.0;
        GeoAuthorSummaryRespVO vo = new GeoAuthorSummaryRespVO();
        vo.setTotalAuthors(totalAuthors);
        vo.setActiveAuthors(activeAuthors);
        vo.setInactiveAuthors(Math.max(0L, totalAuthors - activeAuthors));
        vo.setAvgArticles(avgArticles);
        return vo;
    }

    private void normalizeFields(GeoAuthorDO obj) {
        obj.setName(StrUtil.trim(obj.getName()));
        obj.setBio(StrUtil.nullToEmpty(StrUtil.trim(obj.getBio())));
        obj.setEmail(StrUtil.nullToEmpty(StrUtil.trim(obj.getEmail())));
        obj.setAvatar(StrUtil.nullToEmpty(StrUtil.trim(obj.getAvatar())));
        obj.setWebsite(StrUtil.nullToEmpty(StrUtil.trim(obj.getWebsite())));
        obj.setSocialLinks(StrUtil.nullToEmpty(StrUtil.trim(obj.getSocialLinks())));
    }

    private GeoAuthorDO validateExists(Long id) {
        if (id == null) {
            throw exception(AUTHOR_NOT_EXISTS);
        }
        GeoAuthorDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(AUTHOR_NOT_EXISTS);
        }
        return obj;
    }

}
