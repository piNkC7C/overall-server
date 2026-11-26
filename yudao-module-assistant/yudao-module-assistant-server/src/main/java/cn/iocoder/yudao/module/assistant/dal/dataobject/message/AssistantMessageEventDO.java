package cn.iocoder.yudao.module.assistant.dal.dataobject.message;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI 助手流式事件（可恢复 SSE）
 */
@TableName("assistant_message_event")
@KeySequence("assistant_message_event_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class AssistantMessageEventDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long messageId;
    private Long conversationId;
    /** 消息内单调递增 */
    private Long seq;
    /** SSE event name */
    private String event;
    /** SSE data JSON */
    private String data;

}
