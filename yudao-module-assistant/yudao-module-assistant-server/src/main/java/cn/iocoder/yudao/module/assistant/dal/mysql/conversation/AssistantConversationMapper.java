package cn.iocoder.yudao.module.assistant.dal.mysql.conversation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.assistant.dal.dataobject.conversation.AssistantConversationDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AssistantConversationMapper extends BaseMapperX<AssistantConversationDO> {

    default List<AssistantConversationDO> selectMyList(Long userId) {
        return selectMyListByCursor(userId, null, null, 100);
    }

    /**
     * 按 update_time desc, id desc 游标翻页；cursor 成对传入表示「严格早于该条」。
     */
    default List<AssistantConversationDO> selectMyListByCursor(Long userId, Long cursorId,
                                                               LocalDateTime cursorUpdateTime, int limit) {
        LambdaQueryWrapperX<AssistantConversationDO> wrapper = new LambdaQueryWrapperX<AssistantConversationDO>()
                .eq(AssistantConversationDO::getUserId, userId);
        if (cursorId != null && cursorUpdateTime != null) {
            wrapper.and(w -> w.lt(AssistantConversationDO::getUpdateTime, cursorUpdateTime)
                    .or(inner -> inner.eq(AssistantConversationDO::getUpdateTime, cursorUpdateTime)
                            .lt(AssistantConversationDO::getId, cursorId)));
        }
        return selectList(wrapper
                .orderByDesc(AssistantConversationDO::getUpdateTime)
                .orderByDesc(AssistantConversationDO::getId)
                .last("LIMIT " + Math.max(limit, 1)));
    }

    default void updateRunState(Long id, Integer runStatus, Boolean unread) {
        LambdaUpdateWrapper<AssistantConversationDO> wrapper = new LambdaUpdateWrapper<AssistantConversationDO>()
                .eq(AssistantConversationDO::getId, id)
                .set(AssistantConversationDO::getRunStatus, runStatus);
        if (unread != null) {
            wrapper.set(AssistantConversationDO::getUnread, unread);
        }
        update(null, wrapper);
    }

    default void clearUnread(Long id) {
        update(null, new LambdaUpdateWrapper<AssistantConversationDO>()
                .eq(AssistantConversationDO::getId, id)
                .set(AssistantConversationDO::getUnread, false));
    }

}
