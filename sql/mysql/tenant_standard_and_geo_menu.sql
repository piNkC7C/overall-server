-- GEO menus + Standard package + mail code table
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `system_mail_code` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(64) NOT NULL,
  `code` varchar(16) NOT NULL,
  `scene` int NOT NULL,
  `create_ip` varchar(32) DEFAULT NULL,
  `today_index` int DEFAULT NULL,
  `used` bit(1) NOT NULL DEFAULT b'0',
  `used_time` datetime DEFAULT NULL,
  `used_ip` varchar(32) DEFAULT NULL,
  `creator` varchar(64) DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  PRIMARY KEY (`id`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Top-level: Site list leaf; Social/Content directories
UPDATE `system_menu` SET
  `name`='Site Management', `permission`='geo:site:query', `type`=2, `sort`=2, `parent_id`=0,
  `path`='/site-builder', `icon`='ep:house', `component`='geo/site/index', `component_name`='GeoSite',
  `status`=0, `visible`=b'1', `keep_alive`=b'1', `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=12941;

UPDATE `system_menu` SET
  `name`='Social Accounts', `permission`='', `type`=1, `sort`=3, `parent_id`=0,
  `path`='/social-account', `icon`='ep:share', `component`=NULL, `component_name`=NULL,
  `status`=0, `visible`=b'1', `keep_alive`=b'1', `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=12942;

UPDATE `system_menu` SET
  `name`='Content Management', `permission`='', `type`=1, `sort`=4, `parent_id`=0,
  `path`='/content-mgmt', `icon`='ep:document', `component`=NULL, `component_name`=NULL,
  `status`=0, `visible`=b'1', `keep_alive`=b'1', `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=12943;

-- children (upsert by id)
DELETE FROM system_role_menu WHERE menu_id IN (13121,13122,13131,13146,13170,13176,13177);
DELETE FROM system_menu WHERE id IN (13121,13122,13131,13146,13170,13176,13177);

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13170,'AI Generation','geo:url-import:query',2,1,12943,'ai-generation','ep:magic-stick','geo/url-import/index','GeoUrlImport',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13146,'Asset overview','geo:material:query',2,2,12943,'materials','ep:folder','geo/material/hub','GeoMaterialHub',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13176,'AI Rewrite','geo:rewrite:query',2,3,12943,'rewrite','ep:edit','geo/rewrite/index','GeoRewrite',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13177,'Content production','geo:task:query',2,4,12943,'task','ep:list','geo/task/index','GeoTask',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13131,'Content library','geo:article:query',2,5,12943,'article','ep:document','geo/article/index','GeoArticle',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13121,'Publish sources','geo:channel:query',2,1,12942,'channel','ep:connection','geo/channel/index','GeoChannel',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13122,'Publish jobs','geo:publish-job:query',2,2,12942,'publish-job','ep:promotion','geo/publish-job/index','GeoPublishJob',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

-- Site Management buttons (see also geo_site.sql)
DELETE FROM system_role_menu WHERE menu_id IN (13180,13181,13182);
DELETE FROM system_menu WHERE id IN (13180,13181,13182);
INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13180,'Create Site','geo:site:create',3,1,12941,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13181,'Update Site','geo:site:update',3,2,12941,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13182,'Delete Site','geo:site:delete',3,3,12941,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

-- Standard package id=100
DELETE FROM system_tenant_package WHERE id=100;
INSERT INTO `system_tenant_package`
(`id`,`name`,`status`,`remark`,`menu_ids`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(100,'Standard',0,'CSO product surface + GEO; no platform tenant admin','[474,475,476,477,478,479,480,481,482,483,484,485,486,487,488,489,490,491,492,493,494,495,496,497,498,499,500,501,502,503,504,505,506,507,508,509,510,511,512,513,514,515,516,556,557,558,559,560,561,562,563,564,566,567,568,569,570,571,572,573,574,575,576,577,578,580,594,595,596,735,737,738,739,740,741,742,743,744,745,746,769,770,771,774,775,1449,1450,1451,1452,1453,1454,1455,12941,12942,12943,12950,12951,12952,12953,12954,13121,13122,13131,13146,13170,13176,13177,13180,13181,13182]','1',NOW(),'1',NOW(),b'0');

-- Grant new GEO menus to system super_admin role (id=1 typically) so system tenant sees them
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.id IN (12941,12942,12943,13121,13122,13131,13146,13170,13176,13177,13180,13181,13182)
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu rm WHERE rm.role_id=1 AND rm.menu_id=m.id AND rm.deleted=b'0' AND rm.tenant_id=1
  );
