-- AI 助手会话：运行态 + 未读（流式断连后靠落库续看；列表 dot 用）
ALTER TABLE `assistant_conversation`
  ADD COLUMN `run_status` tinyint NOT NULL DEFAULT 0 COMMENT '0 idle, 1 generating, 2 awaiting' AFTER `agent_session_id`,
  ADD COLUMN `unread` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Unread assistant reply' AFTER `run_status`;
