package cn.iocoder.yudao.module.assistant.service.message;

import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantDecisionReqVO;
import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantMessageRespVO;
import cn.iocoder.yudao.module.assistant.controller.admin.message.vo.AssistantMessageSendReqVO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface AssistantMessageService {

    List<AssistantMessageRespVO> getMyList(Long conversationId, Long userId);

    SseEmitter sendStream(AssistantMessageSendReqVO reqVO, Long userId, String accessToken);

    SseEmitter decisionStream(AssistantDecisionReqVO reqVO, Long userId, String accessToken);

    /** 断连后续订：重放 seq>afterSeq，若仍在生成则挂上进程内直播 */
    SseEmitter resumeStream(Long conversationId, Long messageId, Long afterSeq, Long userId);

    void stopMy(Long conversationId, Long userId);

}
