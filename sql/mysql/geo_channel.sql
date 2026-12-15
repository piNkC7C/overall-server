-- GEO publish sources: built-in platform catalog + custom WordPress / third-party API channels.
-- Custom — not product seed. Idempotent.
SET NAMES utf8mb4;

-- ========== System catalog: built-in social platforms (no tenant) ==========
CREATE TABLE IF NOT EXISTS `geo_publish_platform` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Platform code',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'English name',
  `name_zh` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Chinese name',
  `logo_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Logo path',
  `platform_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Official site URL',
  `account_configurable` bit(1) NOT NULL DEFAULT b'0' COMMENT '1 = add account; 0 = open URL only',
  `sort` int NOT NULL DEFAULT 0 COMMENT 'Sort order',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT 'active/paused',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_geo_publish_platform_code` (`code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO built-in publish platforms';

-- Existing installs: add Chinese name column
SET @geo_pp_name_zh := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_publish_platform' AND COLUMN_NAME = 'name_zh'
);
SET @geo_pp_sql := IF(@geo_pp_name_zh = 0,
  'ALTER TABLE `geo_publish_platform` ADD COLUMN `name_zh` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '''' COMMENT ''Chinese name'' AFTER `name`',
  'SELECT 1');
PREPARE geo_pp_stmt FROM @geo_pp_sql;
EXECUTE geo_pp_stmt;
DEALLOCATE PREPARE geo_pp_stmt;

-- 现行内置四平台；其余物理删除（后续由其他开发补齐）
DELETE FROM `geo_publish_platform` WHERE `id` BETWEEN 92001 AND 92010
   OR `code` IN ('youtube','medium','reddit','quora','pinterest','tiktok');
INSERT INTO `geo_publish_platform`
(`id`,`code`,`name`,`name_zh`,`logo_url`,`platform_url`,`account_configurable`,`sort`,`status`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(92001,'linkedin','LinkedIn','领英','/geo/platforms/linkedin.svg','https://www.linkedin.com/',b'1',10,'active','1',NOW(),'1',NOW(),b'0'),
(92002,'instagram','Instagram','ins','/geo/platforms/instagram.svg','https://www.instagram.com/',b'1',20,'active','1',NOW(),'1',NOW(),b'0'),
(92003,'facebook','Facebook','Facebook','/geo/platforms/facebook.svg','https://www.facebook.com/',b'1',30,'active','1',NOW(),'1',NOW(),b'0'),
(92004,'x','X','X','/geo/platforms/x.svg','https://x.com/',b'1',40,'active','1',NOW(),'1',NOW(),b'0');

-- ========== Tenant-shared custom publish sources ==========
-- Future publish jobs reference geo_channel.id as channelId.
CREATE TABLE IF NOT EXISTS `geo_channel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Source name',
  `publish_method` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'wordpress / third_party_api / social',
  `domain` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Host / domain',
  `endpoint_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Base endpoint URL',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT 'active/paused',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Description',
  `config_json` json NULL COMMENT 'Non-secret connection config',
  `secret` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Encrypted credential',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT 'Tenant ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_geo_channel_tenant_name` (`tenant_id`, `name`) USING BTREE,
  INDEX `idx_geo_channel_tenant_method` (`tenant_id`, `publish_method`) USING BTREE,
  INDEX `idx_geo_channel_tenant_status` (`tenant_id`, `status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO custom publish source (WordPress / third-party API)';

-- Leaf permission + buttons under Publish sources (13121)
UPDATE `system_menu` SET
  `permission`='geo:channel:query', `updater`='1', `update_time`=NOW()
WHERE `id`=13121;

DELETE FROM system_role_menu WHERE menu_id IN (13251,13252,13253);
DELETE FROM system_menu WHERE id IN (13251,13252,13253);

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13251,'Create Publish Source','geo:channel:create',3,1,13121,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13252,'Update Publish Source','geo:channel:update',3,2,13121,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13253,'Delete Publish Source','geo:channel:delete',3,3,13121,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

-- Standard package: append button menu ids
UPDATE system_tenant_package
SET menu_ids = CASE
  WHEN menu_ids LIKE '%13251%' THEN menu_ids
  WHEN menu_ids LIKE '%13121%' THEN REPLACE(menu_ids, '13121,', '13121,13251,13252,13253,')
  ELSE menu_ids
END,
    updater = '1', update_time = NOW()
WHERE id = 100;

-- Grant buttons to any role that already has Publish sources (13121)
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT rm.role_id, m.id, '1', NOW(), '1', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
CROSS JOIN (SELECT 13251 AS id UNION ALL SELECT 13252 UNION ALL SELECT 13253) m
WHERE rm.menu_id = 13121 AND rm.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu x
    WHERE x.role_id = rm.role_id AND x.menu_id = m.id AND x.tenant_id = rm.tenant_id AND x.deleted = b'0'
  );

-- ========== Account management under Social (12942) ==========
UPDATE `system_menu` SET `sort`=3, `updater`='1', `update_time`=NOW() WHERE `id`=13122;

DELETE FROM system_role_menu WHERE menu_id IN (13123, 13254);
DELETE FROM system_menu WHERE id IN (13123, 13254);

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13123,'Account management','geo:social-account:query',2,2,12942,'accounts','ep:user','geo/social-account/index','GeoSocialAccount',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13254,'Create Social Account','geo:social-account:create',3,1,13123,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

UPDATE system_tenant_package
SET menu_ids = CASE
  WHEN menu_ids LIKE '%13123%' THEN menu_ids
  WHEN menu_ids LIKE '%13121%' THEN REPLACE(menu_ids, '13121,13251,13252,13253,', '13121,13251,13252,13253,13123,13254,')
  ELSE menu_ids
END,
    updater = '1', update_time = NOW()
WHERE id = 100;

-- Grant account management (+ restore Social children) to roles that have Social directory
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT rm.role_id, m.id, '1', NOW(), '1', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
CROSS JOIN (
  SELECT 13121 AS id UNION ALL SELECT 13251 UNION ALL SELECT 13252 UNION ALL SELECT 13253
  UNION ALL SELECT 13123 UNION ALL SELECT 13254
  UNION ALL SELECT 13122
) m
WHERE rm.menu_id = 12942 AND rm.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu x
    WHERE x.role_id = rm.role_id AND x.menu_id = m.id AND x.tenant_id = rm.tenant_id AND x.deleted = b'0'
  );
