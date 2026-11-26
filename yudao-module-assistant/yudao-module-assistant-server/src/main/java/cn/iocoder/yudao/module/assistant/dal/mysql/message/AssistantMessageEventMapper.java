package cn.iocoder.yudao.module.assistant.dal.mysql.message;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.assistant.dal.dataobject.message.AssistantMessageEventDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AssistantMessageEventMapper extends BaseMapperX<AssistantMessageEventDO> {

    default List<AssistantMessageEventDO> selectAfterSeq(Long messageId, Long afterSeq) {
        return selectList(new LambdaQueryWrapperX<AssistantMessageEventDO>()
                .eq(AssistantMessageEventDO::getMessageId, messageId)
                .gt(AssistantMessageEventDO::getSeq, afterSeq == null ? 0L : afterSeq)
                .orderByAsc(AssistantMessageEventDO::getSeq));
    }

    default void deleteByConversationId(Long conversationId) {
        delete(new LambdaQueryWrapperX<AssistantMessageEventDO>()
                .eq(AssistantMessageEventDO::getConversationId, conversationId));
    }

    default void deleteByMessageId(Long messageId) {
        delete(new LambdaQueryWrapperX<AssistantMessageEventDO>()
                .eq(AssistantMessageEventDO::getMessageId, messageId));
    }

}
