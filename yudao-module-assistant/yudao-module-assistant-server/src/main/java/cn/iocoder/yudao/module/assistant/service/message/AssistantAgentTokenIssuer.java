package cn.iocoder.yudao.module.assistant.service.message;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.OAuth2TokenCommonApi;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.dto.OAuth2AccessTokenCreateReqDTO;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.dto.OAuth2AccessTokenRespDTO;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.assistant.enums.ErrorCodeConstants.AGENT_TOKEN_FAILED;

/**
 * 为每次算法流签发专用访问令牌。
 * <p>
 * 算法侧工具调用会用这个 token 回调 /admin-api，流可能持续数分钟；若直接下发用户登录 token，
 * 登录 token 临近过期时流中途会 401。专用 token 的权限 = 发起人权限，寿命由 client 配置（{@link #CLIENT_ID}），
 * 流结束即撤销；用户登出时 {@code removeAccessToken(userId, userType)} 会一并清掉。
 */
@Component
@Slf4j
public class AssistantAgentTokenIssuer {

    /** 系统配置的 OAuth2 client：access 有效期即单次流的上限，refresh 极短（不可用于续期） */
    public static final String CLIENT_ID = "assistant-agent";

    @Resource
    private OAuth2TokenCommonApi oauth2TokenApi;

    /**
     * 签发失败直接抛 {@code AGENT_TOKEN_FAILED}，不回退用户登录 token
     * （client 被禁用或缺失时，回退会让专用 token 的边界形同虚设）。
     */
    public String issue(Long userId) {
        try {
            OAuth2AccessTokenRespDTO token = oauth2TokenApi.createAccessToken(new OAuth2AccessTokenCreateReqDTO()
                    .setUserId(userId).setUserType(UserTypeEnum.ADMIN.getValue())
                    .setClientId(CLIENT_ID)).getCheckedData();
            if (token != null && StrUtil.isNotBlank(token.getAccessToken())) {
                return token.getAccessToken();
            }
            log.error("[issue][用户({}) 签发算法专用 token 返回为空]", userId);
        } catch (Exception ex) {
            log.error("[issue][用户({}) 签发算法专用 token 失败，请检查 OAuth2 客户端 {} 是否存在且启用]", userId, CLIENT_ID, ex);
        }
        throw exception(AGENT_TOKEN_FAILED);
    }

    /** 流结束撤销；已撤销或失败只记日志，不影响主流程。 */
    public void revoke(String token) {
        if (StrUtil.isBlank(token)) {
            return;
        }
        try {
            oauth2TokenApi.removeAccessToken(token).getCheckedData();
        } catch (Exception ex) {
            log.warn("[revoke][撤销算法专用 token 失败]", ex);
        }
    }

}
