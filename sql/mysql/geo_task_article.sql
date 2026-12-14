-- GEO 内容生产任务（geo_task / geo_task_run）+ 内容库（geo_article；geo_content_category 表可保留但不作产品能力）
-- 租户共享表（同 geo_site / geo_content）。幂等，可重复执行。
SET NAMES utf8mb4;

-- ========== 内容分类 ==========
CREATE TABLE IF NOT EXISTS `geo_content_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(128) NOT NULL DEFAULT '' COMMENT '分类名称',
  `slug` varchar(160) NOT NULL DEFAULT '' COMMENT 'Slug 标识',
  `description` varchar(512) NOT NULL DEFAULT '' COMMENT '分类描述',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_content_cat_tenant` (`tenant_id`, `sort_order`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO 内容分类（租户共享）';

-- ========== 内容生产任务 ==========
CREATE TABLE IF NOT EXISTS `geo_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(128) NOT NULL DEFAULT '' COMMENT '任务名称',
  `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT '关联 AI 监测项目编号',
  `title_library_id` bigint NOT NULL COMMENT '标题库编号',
  `knowledge_base_ids` varchar(255) NOT NULL DEFAULT '' COMMENT '关联知识库编号列表（逗号分隔，最多5个）',
  `image_library_id` bigint NULL DEFAULT NULL COMMENT '图片库编号（可选）',
  `image_count` int NOT NULL DEFAULT 1 COMMENT '每篇配图数量（0-5）',
  `author_id` bigint NULL DEFAULT NULL COMMENT '指定作者编号（空则随机/默认）',
  `category_id` bigint NULL DEFAULT NULL COMMENT '内容分类编号（可选）',
  `prompt_id` bigint NULL DEFAULT NULL COMMENT '引用的提示词模板编号（可选）',
  `prompt_preset_key` varchar(64) NOT NULL DEFAULT '' COMMENT '引用的内置提示词模板键（可选）',
  `prompt_template` mediumtext NULL COMMENT '提示词模板正文',
  `system_prompt` text NULL COMMENT '系统提示词',
  `language` varchar(20) NOT NULL DEFAULT 'en-US' COMMENT '目标生成语言',
  `need_review` bit(1) NOT NULL DEFAULT b'1' COMMENT '生成后是否需要人工审核',
  `publish_interval_minutes` int NOT NULL DEFAULT 60 COMMENT '自动生产间隔（分钟）',
  `article_limit` int NOT NULL DEFAULT 10 COMMENT '文章生成总数上限',
  `draft_limit` int NOT NULL DEFAULT 10 COMMENT '草稿池上限',
  `is_loop` bit(1) NOT NULL DEFAULT b'0' COMMENT '标题用尽后是否循环',
  `status` varchar(32) NOT NULL DEFAULT 'paused' COMMENT '任务状态：active/paused',
  `created_count` int NOT NULL DEFAULT 0 COMMENT '已生成文章数',
  `title_cursor` int NOT NULL DEFAULT 0 COMMENT '标题消费游标',
  `last_run_time` datetime NULL DEFAULT NULL COMMENT '最近运行时间',
  `next_run_time` datetime NULL DEFAULT NULL COMMENT '下次计划运行时间',
  `last_error_message` varchar(1000) NOT NULL DEFAULT '' COMMENT '最近一次错误信息',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_task_tenant_status` (`tenant_id`, `status`, `next_run_time`),
  INDEX `idx_geo_task_tenant_project` (`tenant_id`, `aimonitor_project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO 内容生产任务（租户共享）';

-- ========== 内容生产任务运行记录 ==========
CREATE TABLE IF NOT EXISTS `geo_task_run` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `task_id` bigint NOT NULL COMMENT '任务编号',
  `status` varchar(32) NOT NULL DEFAULT 'running' COMMENT '运行状态：running/completed/failed',
  `title_id` bigint NULL DEFAULT NULL COMMENT '本次使用的标题编号',
  `title_text` varchar(255) NOT NULL DEFAULT '' COMMENT '本次使用的标题文案',
  `article_id` bigint NULL DEFAULT NULL COMMENT '生成的文章编号',
  `duration_ms` bigint NOT NULL DEFAULT 0 COMMENT '执行耗时（毫秒）',
  `error_message` varchar(1000) NOT NULL DEFAULT '' COMMENT '错误信息',
  `started_at` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `finished_at` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_task_run_task` (`tenant_id`, `task_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO 内容生产任务运行记录（租户共享）';

-- ========== 内容库文章 ==========
CREATE TABLE IF NOT EXISTS `geo_article` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `task_id` bigint NULL DEFAULT NULL COMMENT '来源生产任务编号',
  `title_id` bigint NULL DEFAULT NULL COMMENT '来源标题编号',
  `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT '关联 AI 监测项目编号',
  `category_id` bigint NULL DEFAULT NULL COMMENT '内容分类编号',
  `author_id` bigint NULL DEFAULT NULL COMMENT '署名作者编号',
  `title` varchar(255) NOT NULL DEFAULT '' COMMENT '文章标题',
  `slug` varchar(255) NOT NULL DEFAULT '' COMMENT 'Slug 标识',
  `excerpt` varchar(1000) NOT NULL DEFAULT '' COMMENT '文章摘要',
  `content` longtext NULL COMMENT 'Markdown 正文',
  `keywords` varchar(500) NOT NULL DEFAULT '' COMMENT 'SEO 关键词（逗号分隔）',
  `meta_description` varchar(500) NOT NULL DEFAULT '' COMMENT 'SEO 描述',
  `cover_image` varchar(1024) NOT NULL DEFAULT '' COMMENT '封面/首图 URL',
  `language` varchar(20) NOT NULL DEFAULT 'en-US' COMMENT '文章语言',
  `content_origin` varchar(32) NOT NULL DEFAULT 'manual' COMMENT '来源类型：task/manual',
  `status` varchar(32) NOT NULL DEFAULT 'draft' COMMENT '发布状态：draft/published',
  `review_status` varchar(32) NOT NULL DEFAULT 'pending' COMMENT '审核状态：pending/approved/rejected',
  `review_note` varchar(500) NOT NULL DEFAULT '' COMMENT '审核意见',
  `reviewed_by` varchar(64) NOT NULL DEFAULT '' COMMENT '审核人',
  `reviewed_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `published_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `trashed` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否在回收站',
  `trashed_time` datetime NULL DEFAULT NULL COMMENT '移入回收站时间',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_article_tenant_trash` (`tenant_id`, `trashed`, `id`),
  INDEX `idx_geo_article_task` (`tenant_id`, `task_id`, `trashed`),
  INDEX `idx_geo_article_author` (`tenant_id`, `author_id`, `trashed`),
  INDEX `idx_geo_article_review` (`tenant_id`, `trashed`, `review_status`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO 内容库文章（租户共享）';

-- ========== 文章修改历史（草稿池修订；租户共享）==========
CREATE TABLE IF NOT EXISTS `geo_article_revision` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `article_id` bigint NOT NULL COMMENT '文章编号',
  `source` varchar(32) NOT NULL DEFAULT 'manual' COMMENT '来源：ai_generate/manual/restore/publish',
  `summary` varchar(255) NOT NULL DEFAULT '' COMMENT '修订摘要',
  `content` longtext NULL COMMENT '正文快照（Markdown）',
  `title` varchar(255) NOT NULL DEFAULT '' COMMENT '标题快照',
  `published_to_library` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否标注为已发布到内容库的版本',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_article_rev_article` (`tenant_id`, `article_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO 文章修改历史（租户共享）';

-- ========== 内容生产两级菜单（目录 13177 → 生产任务 13249 / 草稿池 13250）==========
-- 幂等：将旧叶子 13177 升为目录，并补齐子菜单
UPDATE `system_menu`
SET `name`='Content production', `permission`='', `type`=1, `sort`=4, `parent_id`=12943,
    `path`='production', `icon`='ep:list', `component`='', `component_name`='',
    `always_show`=b'1', `updater`='1', `update_time`=NOW(), `deleted`=b'0'
WHERE `id`=13177;

DELETE FROM system_role_menu WHERE menu_id IN (13249, 13250);
DELETE FROM system_menu WHERE id IN (13249, 13250);
INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13249,'Production tasks','geo:task:query',2,1,13177,'task','ep:list','geo/task/index','GeoTask',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13250,'Draft pool','geo:article:query',2,2,13177,'draft-pool','ep:edit-pen','geo/article/draft-pool','GeoDraftPool',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

-- ========== 按钮菜单（parent: 13249 生产任务 / 13131 内容库）==========
DELETE FROM system_role_menu WHERE menu_id BETWEEN 13240 AND 13248;
DELETE FROM system_menu WHERE id BETWEEN 13240 AND 13248;

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13240,'Create Content Task','geo:task:create',3,1,13249,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13241,'Update Content Task','geo:task:update',3,2,13249,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13242,'Delete Content Task','geo:task:delete',3,3,13249,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13243,'Run Content Task','geo:task:run',3,4,13249,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13244,'Create Article','geo:article:create',3,1,13131,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13245,'Update Article','geo:article:update',3,2,13131,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13246,'Delete Article','geo:article:delete',3,3,13131,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13247,'Review Article','geo:article:review',3,4,13131,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13248,'Publish Article','geo:article:publish',3,5,13131,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

UPDATE `system_menu` SET `permission`='geo:article:query', `updater`='1', `update_time`=NOW() WHERE `id`=13131;

-- Standard 套餐追加生产任务/草稿池叶子与按钮（幂等）
UPDATE system_tenant_package
SET menu_ids = CONCAT(TRIM(TRAILING ']' FROM menu_ids),
  ',13249,13250,13240,13241,13242,13243,13244,13245,13246,13247,13248]'),
    updater = '1', update_time = NOW()
WHERE id = 100 AND menu_ids NOT LIKE '%13249%';

-- 已有 GEO 内容目录（12943）的角色补齐内容生产子菜单与按钮权限
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT DISTINCT rm.role_id, m.id, '1', NOW(), '1', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
CROSS JOIN (
  SELECT 13177 AS id UNION SELECT 13249 UNION SELECT 13250 UNION SELECT 13131
  UNION SELECT 13240 UNION SELECT 13241 UNION SELECT 13242 UNION SELECT 13243
  UNION SELECT 13244 UNION SELECT 13245 UNION SELECT 13246 UNION SELECT 13247 UNION SELECT 13248
) m
WHERE rm.menu_id = 12943 AND rm.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu x
    WHERE x.role_id = rm.role_id AND x.menu_id = m.id AND x.tenant_id = rm.tenant_id AND x.deleted = b'0'
  );
