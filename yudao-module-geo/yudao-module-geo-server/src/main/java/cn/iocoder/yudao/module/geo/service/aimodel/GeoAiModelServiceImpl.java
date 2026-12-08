package cn.iocoder.yudao.module.geo.service.aimodel;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.aimodel.vo.GeoAiModelSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.aimodel.GeoAiModelDO;
import cn.iocoder.yudao.module.geo.dal.mysql.aimodel.GeoAiModelMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.AI_MODEL_NOT_EXISTS;

@Service
@Validated
public class GeoAiModelServiceImpl implements GeoAiModelService {

    @Resource
    private GeoAiModelMapper mapper;

    @Override
    public Long create(GeoAiModelSaveReqVO createReqVO) {
        GeoAiModelDO obj = BeanUtils.toBean(createReqVO, GeoAiModelDO.class);
        if (obj.getFailoverPriority() == null) { obj.setFailoverPriority(100); }
        if (obj.getStatus() == null || obj.getStatus().isEmpty()) { obj.setStatus("active"); }
        if (obj.getModelType() == null || obj.getModelType().isEmpty()) { obj.setModelType("chat"); }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoAiModelSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoAiModelDO updateObj = BeanUtils.toBean(updateReqVO, GeoAiModelDO.class);
        if (updateObj.getFailoverPriority() == null) { updateObj.setFailoverPriority(100); }
        if (updateObj.getStatus() == null || updateObj.getStatus().isEmpty()) { updateObj.setStatus("active"); }
        if (updateObj.getModelType() == null || updateObj.getModelType().isEmpty()) { updateObj.setModelType("chat"); }
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoAiModelDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoAiModelDO> getPage(GeoAiModelPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    @Override
    public List<GeoAiModelDO> getSimpleList(String modelType) {
        return mapper.selectList(new LambdaQueryWrapperX<GeoAiModelDO>()
                .eq(GeoAiModelDO::getStatus, "active")
                .eqIfPresent(GeoAiModelDO::getModelType, StrUtil.blankToDefault(modelType, null))
                .orderByAsc(GeoAiModelDO::getFailoverPriority)
                .orderByAsc(GeoAiModelDO::getId));
    }

    private GeoAiModelDO validateExists(Long id) {
        if (id == null) {
            throw exception(AI_MODEL_NOT_EXISTS);
        }
        GeoAiModelDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(AI_MODEL_NOT_EXISTS);
        }
        return obj;
    }

}
