-- GEO site table + Site Management button permissions. Custom — not product seed.
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `geo_site` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Site name',
  `primary_domain` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Primary domain',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'draft' COMMENT 'draft/online/offline',
  `delivery_region` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'global' COMMENT 'china/global',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Remark',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT 'Creator',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT 'Updater',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT 'Deleted',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT 'Tenant ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_geo_site_tenant_name` (`tenant_id`, `name`) USING BTREE,
  INDEX `idx_geo_site_tenant_status` (`tenant_id`, `status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'GEO site';

-- Leaf permission + buttons under Site Management (12941)
UPDATE `system_menu` SET
  `permission`='geo:site:query', `updater`='1', `update_time`=NOW()
WHERE `id`=12941;

DELETE FROM system_role_menu WHERE menu_id IN (13180,13181,13182);
DELETE FROM system_menu WHERE id IN (13180,13181,13182);

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13180,'Create Site','geo:site:create',3,1,12941,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13181,'Update Site','geo:site:update',3,2,12941,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13182,'Delete Site','geo:site:delete',3,3,12941,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

-- Standard package: append button menu ids
UPDATE system_tenant_package
SET menu_ids = REPLACE(menu_ids, ',13177]', ',13177,13180,13181,13182]'),
    updater = '1', update_time = NOW()
WHERE id = 100 AND menu_ids NOT LIKE '%13180%';

-- Grant buttons to any role that already has Site Management (12941)
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT rm.role_id, m.id, '1', NOW(), '1', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
CROSS JOIN (SELECT 13180 AS id UNION ALL SELECT 13181 UNION ALL SELECT 13182) m
WHERE rm.menu_id = 12941 AND rm.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu x
    WHERE x.role_id = rm.role_id AND x.menu_id = m.id AND x.tenant_id = rm.tenant_id AND x.deleted = b'0'
  );
