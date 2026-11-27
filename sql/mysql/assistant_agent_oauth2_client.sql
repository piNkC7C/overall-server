-- AI assistant: OAuth2 client for per-stream agent tokens (see AssistantAgentTokenIssuer)
-- 令牌由后端内部 createAccessToken 签发，不走 /system/oauth2/token：
--   secret 为插入时随机生成（无人需要知道）；授权类型仅占位 refresh_token，不开放 client_credentials
--   access_token_validity_seconds = 单次算法流的 token 兜底上限 2 小时（流结束即撤销，正常不会走到这里）
--   refresh_token_validity_seconds 极短：签发时附带的 refresh 行不可用于续期
-- 禁用/删除/改名该客户端会立即撤销其已签发令牌，助手流随之无法启动（签发失败直接报错，不回退用户 token）
-- 幂等：已存在则跳过
INSERT INTO `system_oauth2_client` (`client_id`, `secret`, `name`, `logo`, `description`, `status`,
  `access_token_validity_seconds`, `refresh_token_validity_seconds`, `redirect_uris`, `authorized_grant_types`,
  `scopes`, `auto_approve_scopes`, `authorities`, `resource_ids`, `additional_information`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'assistant-agent', REPLACE(UUID(), '-', ''), 'AI assistant agent', '', 'Per-stream tokens for assistant tool calls. Not for sign-in.', 0,
  7200, 60, '[]', '["refresh_token"]',
  '[]', '[]', '[]', '[]', '{}',
  'admin', NOW(), 'admin', NOW(), b'0'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `system_oauth2_client` WHERE `client_id` = 'assistant-agent' AND `deleted` = b'0'
);
