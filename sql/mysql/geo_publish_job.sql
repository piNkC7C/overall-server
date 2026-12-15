-- GEO publish jobs (execution) + source binds on task/article + minimal social accounts.
-- Idempotent.
SET NAMES utf8mb4;

-- ========== Minimal social accounts (tenant-shared shell) ==========
CREATE TABLE IF NOT EXISTS `geo_social_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `platform_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Built-in platform code',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Display name',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT 'active/paused',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT 'Tenant ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_geo_social_account_tenant_platform` (`tenant_id`, `platform_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO social publish account (shell)';

-- ========== Publish source binds on task / article ==========
CREATE TABLE IF NOT EXISTS `geo_publish_source_bind` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `owner_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'task / article',
  `owner_id` bigint NOT NULL COMMENT 'Task or article id',
  `target_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'social / wordpress / third_party_api / site',
  `platform_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Social platform code',
  `social_account_id` bigint NULL DEFAULT NULL COMMENT 'geo_social_account.id',
  `channel_id` bigint NULL DEFAULT NULL COMMENT 'geo_channel.id',
  `site_id` bigint NULL DEFAULT NULL COMMENT 'geo_site.id',
  `sort` int NOT NULL DEFAULT 0 COMMENT 'Sort order',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT 'Tenant ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_geo_publish_bind_owner` (`tenant_id`, `owner_type`, `owner_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO publish source binds on task/article';

-- ========== Publish job (one execution) ==========
CREATE TABLE IF NOT EXISTS `geo_publish_job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Job display name',
  `trigger_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'manual' COMMENT 'article_one_click / manual / retry',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'queued' COMMENT 'queued/running/completed/failed',
  `current_step` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'validate' COMMENT 'Progress step key',
  `progress_percent` int NOT NULL DEFAULT 0 COMMENT '0-100',
  `error_message` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Error message',
  `logs_json` json NULL COMMENT 'Activity log JSON array',
  `article_count` int NOT NULL DEFAULT 0 COMMENT 'Article count',
  `target_count` int NOT NULL DEFAULT 0 COMMENT 'Target count per article set',
  `item_count` int NOT NULL DEFAULT 0 COMMENT 'Item count',
  `success_count` int NOT NULL DEFAULT 0 COMMENT 'Success item count',
  `failed_count` int NOT NULL DEFAULT 0 COMMENT 'Failed item count',
  `started_time` datetime NULL DEFAULT NULL COMMENT 'Started time',
  `finished_time` datetime NULL DEFAULT NULL COMMENT 'Finished time',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT 'Tenant ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_geo_publish_job_tenant_status` (`tenant_id`, `status`) USING BTREE,
  INDEX `idx_geo_publish_job_tenant_time` (`tenant_id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO publish job execution';

-- Existing installs: job display name
SET @geo_pj_name := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_publish_job' AND COLUMN_NAME = 'name'
);
SET @geo_pj_sql := IF(@geo_pj_name = 0,
  'ALTER TABLE `geo_publish_job` ADD COLUMN `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '''' COMMENT ''Job display name'' AFTER `id`',
  'SELECT 1');
PREPARE geo_pj_stmt FROM @geo_pj_sql;
EXECUTE geo_pj_stmt;
DEALLOCATE PREPARE geo_pj_stmt;

CREATE TABLE IF NOT EXISTS `geo_publish_job_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `job_id` bigint NOT NULL COMMENT 'geo_publish_job.id',
  `article_id` bigint NOT NULL COMMENT 'geo_article.id',
  `article_title` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Article title snapshot',
  `target_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'social / wordpress / third_party_api / site',
  `target_label` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Display label snapshot',
  `platform_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Platform code snapshot',
  `social_account_id` bigint NULL DEFAULT NULL COMMENT 'Account id snapshot',
  `channel_id` bigint NULL DEFAULT NULL COMMENT 'Channel id snapshot',
  `site_id` bigint NULL DEFAULT NULL COMMENT 'Site id snapshot',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending' COMMENT 'pending/running/success/failed',
  `remote_url` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Remote URL',
  `error_message` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Error message',
  `sort` int NOT NULL DEFAULT 0 COMMENT 'Sort order',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT 'Tenant ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_geo_publish_job_item_job` (`tenant_id`, `job_id`) USING BTREE,
  INDEX `idx_geo_publish_job_item_article` (`tenant_id`, `article_id`, `job_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO publish job item';

-- ========== Menus: Publish jobs buttons under 13122 ==========
UPDATE `system_menu` SET
  `permission`='geo:publish-job:query', `name`='Publish jobs', `component`='geo/publish-job/index',
  `component_name`='GeoPublishJob', `updater`='1', `update_time`=NOW()
WHERE `id`=13122;

DELETE FROM system_role_menu WHERE menu_id IN (13255, 13256, 13257);
DELETE FROM system_menu WHERE id IN (13255, 13256, 13257);

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13255,'Create Publish Job','geo:publish-job:create',3,1,13122,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13256,'Delete Publish Job','geo:publish-job:delete',3,2,13122,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13257,'Retry Publish Job','geo:publish-job:retry',3,3,13122,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

UPDATE system_tenant_package
SET menu_ids = CASE
  WHEN menu_ids LIKE '%13255%' THEN menu_ids
  WHEN menu_ids LIKE '%13122%' THEN REPLACE(menu_ids, '13122,', '13122,13255,13256,13257,')
  ELSE menu_ids
END,
    updater = '1', update_time = NOW()
WHERE id = 100;

INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT rm.role_id, m.id, '1', NOW(), '1', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
CROSS JOIN (SELECT 13255 AS id UNION ALL SELECT 13256 UNION ALL SELECT 13257) m
WHERE rm.menu_id = 13122 AND rm.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu x
    WHERE x.role_id = rm.role_id AND x.menu_id = m.id AND x.tenant_id = rm.tenant_id AND x.deleted = b'0'
  );
