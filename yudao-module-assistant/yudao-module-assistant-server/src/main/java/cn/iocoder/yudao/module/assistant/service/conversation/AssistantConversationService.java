package cn.iocoder.yudao.module.assistant.service.conversation;

import cn.iocoder.yudao.module.assistant.controller.admin.conversation.vo.AssistantConversationCursorReqVO;
import cn.iocoder.yudao.module.assistant.dal.dataobject.conversation.AssistantConversationDO;

import java.util.List;

public interface AssistantConversationService {

    List<AssistantConversationDO> getMyList(Long userId);

    /**
     * 游标分页；返回至多 pageSize 条，调用方用 size==pageSize 判断是否可能还有更多。
     */
    List<AssistantConversationDO> getMyListByCursor(Long userId, AssistantConversationCursorReqVO reqVO);

    void deleteMy(Long id, Long userId);

    AssistantConversationDO validateMy(Long id, Long userId);

    /** 打开会话时清除未读 */
    void markRead(Long id, Long userId);

    /** 同步运行态 / 未读（消息流写库时调用） */
    void syncRunState(Long id, Integer runStatus, boolean markUnread);

}
