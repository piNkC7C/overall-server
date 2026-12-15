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

-- Top-level short names（与 AI Monitoring 同级：Sites / Social / Content）
UPDATE `system_menu` SET
  `name`='Sites', `permission`='geo:site:query', `type`=2, `sort`=2, `parent_id`=0,
  `path`='/site-builder', `icon`='ep:house', `component`='geo/site/index', `component_name`='GeoSite',
  `status`=0, `visible`=b'1', `keep_alive`=b'1', `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=12941;

UPDATE `system_menu` SET
  `name`='Social', `permission`='', `type`=1, `sort`=3, `parent_id`=0,
  `path`='/social-account', `icon`='ep:share', `component`=NULL, `component_name`=NULL,
  `status`=0, `visible`=b'1', `keep_alive`=b'1', `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=12942;

UPDATE `system_menu` SET
  `name`='Content', `permission`='', `type`=1, `sort`=4, `parent_id`=0,
  `path`='/content-mgmt', `icon`='ep:document', `component`=NULL, `component_name`=NULL,
  `status`=0, `visible`=b'1', `keep_alive`=b'1', `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=12943;

-- children (upsert by id)；内容生产 13177 为目录，下挂生产任务 13249 / 草稿池 13250
DELETE FROM system_role_menu WHERE menu_id IN (13121,13123,13254,13122,13131,13146,13170,13176,13177,13249,13250);
DELETE FROM system_menu WHERE id IN (13121,13123,13254,13122,13131,13146,13170,13176,13177,13249,13250);

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13170,'AI Collection','geo:url-import:query',2,1,12943,'ai-generation','ep:magic-stick','geo/url-import/index','GeoUrlImport',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13146,'Asset Management','geo:material:query',2,2,12943,'materials','ep:folder','geo/material/hub','GeoMaterialHub',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13176,'AI Rewrite','geo:rewrite:query',2,3,12943,'rewrite','ep:edit','geo/rewrite/index','GeoRewrite',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13177,'Content production','',1,4,12943,'production','ep:list','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13249,'Production tasks','geo:task:query',2,1,13177,'task','ep:list','geo/task/index','GeoTask',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13250,'Draft pool','geo:article:query',2,2,13177,'draft-pool','ep:edit-pen','geo/article/draft-pool','GeoDraftPool',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13131,'Content library','geo:article:query',2,5,12943,'article','ep:document','geo/article/index','GeoArticle',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13121,'Publish sources','geo:channel:query',2,1,12942,'channel','ep:connection','geo/channel/index','GeoChannel',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13123,'Account management','geo:social-account:query',2,2,12942,'accounts','ep:user','geo/social-account/index','GeoSocialAccount',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13254,'Create Social Account','geo:social-account:create',3,1,13123,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13122,'Publish jobs','geo:publish-job:query',2,3,12942,'publish-job','ep:promotion','geo/publish-job/index','GeoPublishJob',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

-- Sites buttons (see also geo_site.sql)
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
-- menu_ids = 客户租户全量菜单 = tenant_admin 上限；其它角色开通时按 Overall 同职责角色 ∩ 本套餐
(100,'Standard',0,'Tenant full menus (= tenant_admin); no platform tenant/package/visit','[512,513,1,514,515,3,516,4,5,7,8,23,24,25,26,27,28,29,30,31,32,33,34,39,40,41,42,43,556,44,557,45,558,46,559,47,560,561,562,563,564,566,567,568,569,570,571,572,573,574,575,576,577,578,580,78,79,80,594,595,596,115,116,117,12940,12941,12942,12943,148,149,12950,150,12951,151,12952,152,12953,153,12954,154,155,156,157,158,12960,160,12961,161,12962,162,12963,163,164,165,166,167,168,169,170,171,172,173,174,175,176,177,178,179,180,735,737,738,739,740,741,742,743,744,745,746,747,748,749,750,751,752,753,754,755,756,757,758,759,760,761,762,763,764,765,766,767,768,769,770,771,774,775,13121,13251,13252,13253,13123,13254,13122,13131,848,13146,13170,13176,13177,13249,13250,13180,13181,13182,1449,1450,1451,1452,1453,1454,1455,474,475,476,477,478,479,480,5088,481,5089,482,5090,483,5091,484,485,486,487,488,489,490,491,492,493,494,495,496,497,498,499,500,501,502,503,504,505,506,507,508,509,510,511]','1',NOW(),'1',NOW(),b'0');

-- Grant new GEO menus to system super_admin role (id=1 typically) so system tenant sees them
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.id IN (12941,12942,12943,13121,13251,13252,13253,13123,13254,13122,13131,13146,13170,13176,13177,13249,13250,13180,13181,13182)
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu rm WHERE rm.role_id=1 AND rm.menu_id=m.id AND rm.deleted=b'0' AND rm.tenant_id=1
  );
