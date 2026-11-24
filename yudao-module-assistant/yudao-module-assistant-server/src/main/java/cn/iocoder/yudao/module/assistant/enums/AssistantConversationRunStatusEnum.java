package cn.iocoder.yudao.module.assistant.enums;

/**
 * 助手会话运行态（列表圆点 / 断连后续看）
 */
public interface AssistantConversationRunStatusEnum {

    /** 空闲 */
    int IDLE = 0;
    /** 生成中（含工具调用） */
    int GENERATING = 1;
    /** 等待用户确认写操作 */
    int AWAITING = 2;

}
