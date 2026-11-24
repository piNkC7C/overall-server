package cn.iocoder.yudao.module.system.dal.mysql.mail;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.mail.MailCodeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailCodeMapper extends BaseMapperX<MailCodeDO> {

    default MailCodeDO selectLastByEmail(String email, String code, Integer scene) {
        return selectOne(new LambdaQueryWrapperX<MailCodeDO>()
                .eq(MailCodeDO::getEmail, email)
                .eqIfPresent(MailCodeDO::getCode, code)
                .eqIfPresent(MailCodeDO::getScene, scene)
                .orderByDesc(MailCodeDO::getId)
                .last("LIMIT 1"));
    }
}
