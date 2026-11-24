package cn.iocoder.yudao.module.system.service.mail;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.iocoder.yudao.module.system.dal.dataobject.mail.MailCodeDO;
import cn.iocoder.yudao.module.system.dal.mysql.mail.MailCodeMapper;
import cn.iocoder.yudao.module.system.enums.mail.EmailCodeSceneEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.hutool.core.util.RandomUtil.randomInt;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.isToday;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class EmailCodeServiceImpl implements EmailCodeService {

    @Resource
    private MailCodeMapper mailCodeMapper;

    /** mock：不发 SMTP，日志打码；校验仍走库 */
    @Value("${yudao.mail-code.mock-enable:true}")
    private Boolean mockEnable;

    @Value("${yudao.mail-code.expire-times:600}")
    private Integer expireSeconds;

    @Override
    public void sendCode(String email, Integer scene, String createIp) {
        EmailCodeSceneEnum sceneEnum = EmailCodeSceneEnum.valueOfScene(scene);
        if (sceneEnum == null) {
            throw exception(SMS_CODE_NOT_FOUND);
        }
        MailCodeDO last = mailCodeMapper.selectLastByEmail(email, null, null);
        if (last != null) {
            if (LocalDateTimeUtil.between(last.getCreateTime(), LocalDateTime.now()).toMillis() < 60_000L) {
                throw exception(SMS_CODE_SEND_TOO_FAST);
            }
            if (isToday(last.getCreateTime()) && last.getTodayIndex() != null && last.getTodayIndex() >= 20) {
                throw exception(SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY);
            }
        }
        String code = String.format("%06d", randomInt(0, 1_000_000));
        MailCodeDO row = MailCodeDO.builder()
                .email(email).code(code).scene(scene).createIp(createIp)
                .todayIndex(last != null && isToday(last.getCreateTime()) ? last.getTodayIndex() + 1 : 1)
                .used(false).build();
        mailCodeMapper.insert(row);
        if (Boolean.TRUE.equals(mockEnable)) {
            log.info("[mail-code][MOCK] email={} scene={} code={}", email, scene, code);
        } else {
            // 真实发送后续接 MailSendService；当前默认 mock
            log.info("[mail-code] mock-enable=false but SMTP wiring deferred; code logged: {}", code);
        }
    }

    @Override
    public void useCode(String email, String code, Integer scene, String usedIp) {
        MailCodeDO last = mailCodeMapper.selectLastByEmail(email, code, scene);
        if (last == null) {
            throw exception(SMS_CODE_NOT_FOUND);
        }
        if (Boolean.TRUE.equals(last.getUsed())) {
            throw exception(SMS_CODE_USED);
        }
        if (last.getCreateTime().plusSeconds(expireSeconds).isBefore(LocalDateTime.now())) {
            throw exception(SMS_CODE_EXPIRED);
        }
        mailCodeMapper.updateById(MailCodeDO.builder().id(last.getId())
                .used(true).usedTime(LocalDateTime.now()).usedIp(usedIp).build());
    }
}
