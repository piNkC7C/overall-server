package cn.iocoder.yudao.module.system.service.mail;

public interface EmailCodeService {
    void sendCode(String email, Integer scene, String createIp);
    void useCode(String email, String code, Integer scene, String usedIp);
}
