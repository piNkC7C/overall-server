package cn.iocoder.yudao.module.assistant.service.conversation;

import cn.iocoder.yudao.module.assistant.controller.admin.conversation.vo.AssistantConversationCursorReqVO;
import cn.iocoder.yudao.module.assistant.dal.dataobject.conversation.AssistantConversationDO;
import cn.iocoder.yudao.module.assistant.dal.mysql.conversation.AssistantConversationMapper;
import cn.iocoder.yudao.module.assistant.dal.mysql.message.AssistantMessageEventMapper;
import cn.iocoder.yudao.module.assistant.dal.mysql.message.AssistantMessageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.assistant.enums.ErrorCodeConstants.CONVERSATION_NOT_FOUND;

@Service
@Validated
public class AssistantConversationServiceImpl implements AssistantConversationService {

    private static final int DEFAULT_PAGE_SIZE = 20;

    @Resource
    private AssistantConversationMapper conversationMapper;
    @Resource
    private AssistantMessageMapper messageMapper;
    @Resource
    private AssistantMessageEventMapper messageEventMapper;

    @Override
    public List<AssistantConversationDO> getMyList(Long userId) {
        return conversationMapper.selectMyList(userId);
    }

    @Override
    public List<AssistantConversationDO> getMyListByCursor(Long userId, AssistantConversationCursorReqVO reqVO) {
        int pageSize = reqVO.getPageSize() == null ? DEFAULT_PAGE_SIZE : reqVO.getPageSize();
        Long cursorId = reqVO.getCursorId();
        // 成对才生效，避免半截游标误筛
        if (cursorId == null || reqVO.getCursorUpdateTime() == null) {
            cursorId = null;
        }
        return conversationMapper.selectMyListByCursor(userId, cursorId, reqVO.getCursorUpdateTime(), pageSize);
    }

    @Override
    public void deleteMy(Long id, Long userId) {
        validateMy(id, userId);
        messageEventMapper.deleteByConversationId(id);
        messageMapper.deleteByConversationId(id);
        conversationMapper.deleteById(id);
    }

    @Override
    public AssistantConversationDO validateMy(Long id, Long userId) {
        AssistantConversationDO conversation = conversationMapper.selectById(id);
        if (conversation == null || !userId.equals(conversation.getUserId())) {
            throw exception(CONVERSATION_NOT_FOUND);
        }
        return conversation;
    }

    @Override
    public void markRead(Long id, Long userId) {
        validateMy(id, userId);
        conversationMapper.clearUnread(id);
    }

    @Override
    public void syncRunState(Long id, Integer runStatus, boolean markUnread) {
        if (id == null || runStatus == null) {
            return;
        }
        // 生成中/待确认必须清未读；完成才标未读。勿传 null 跳过，否则误标未读后无法恢复
        conversationMapper.updateRunState(id, runStatus, markUnread ? Boolean.TRUE : Boolean.FALSE);
    }

}
