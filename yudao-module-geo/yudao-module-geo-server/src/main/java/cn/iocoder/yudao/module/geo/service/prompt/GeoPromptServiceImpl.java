package cn.iocoder.yudao.module.geo.service.prompt;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptPageReqVO;
import cn.iocoder.yudao.module.geo.controller.admin.prompt.vo.GeoPromptSaveReqVO;
import cn.iocoder.yudao.module.geo.dal.dataobject.prompt.GeoPromptDO;
import cn.iocoder.yudao.module.geo.dal.mysql.prompt.GeoPromptMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.geo.enums.ErrorCodeConstants.PROMPT_NOT_EXISTS;

@Service
@Validated
public class GeoPromptServiceImpl implements GeoPromptService {

    @Resource
    private GeoPromptMapper mapper;

    @Override
    public Long create(GeoPromptSaveReqVO createReqVO) {
        GeoPromptDO obj = BeanUtils.toBean(createReqVO, GeoPromptDO.class);
        if (obj.getStatus() == null || obj.getStatus().isEmpty()) { obj.setStatus("active"); }
        if (obj.getScene() == null || obj.getScene().isEmpty()) { obj.setScene("general"); }
        mapper.insert(obj);
        return obj.getId();
    }

    @Override
    public void update(GeoPromptSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        GeoPromptDO updateObj = BeanUtils.toBean(updateReqVO, GeoPromptDO.class);
        if (updateObj.getStatus() == null || updateObj.getStatus().isEmpty()) { updateObj.setStatus("active"); }
        if (updateObj.getScene() == null || updateObj.getScene().isEmpty()) { updateObj.setScene("general"); }
        mapper.updateById(updateObj);
    }

    @Override
    public void delete(Long id) {
        validateExists(id);
        mapper.deleteById(id);
    }

    @Override
    public GeoPromptDO get(Long id) {
        return validateExists(id);
    }

    @Override
    public PageResult<GeoPromptDO> getPage(GeoPromptPageReqVO pageReqVO) {
        return mapper.selectPage(pageReqVO);
    }

    private GeoPromptDO validateExists(Long id) {
        if (id == null) {
            throw exception(PROMPT_NOT_EXISTS);
        }
        GeoPromptDO obj = mapper.selectById(id);
        if (obj == null) {
            throw exception(PROMPT_NOT_EXISTS);
        }
        return obj;
    }

}
