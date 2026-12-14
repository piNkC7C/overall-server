-- GEO 草稿池与内容库分表（幂等）
-- 草稿 geo_article_draft；修订挂 draft_id；内容库 geo_article 仅存已发布文章（来源 ai / manual）
SET NAMES utf8mb4;

-- ========== 草稿池 ==========
CREATE TABLE IF NOT EXISTS `geo_article_draft` (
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
  `library_article_id` bigint NULL DEFAULT NULL COMMENT '已发布到内容库的文章编号',
  `published_revision_id` bigint NULL DEFAULT NULL COMMENT '最近一次发布对应的修订编号',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_draft_tenant` (`tenant_id`, `id`),
  INDEX `idx_geo_draft_task` (`tenant_id`, `task_id`),
  INDEX `idx_geo_draft_library` (`tenant_id`, `library_article_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO 内容生产草稿池（租户共享）';

-- 修订表：article_id → draft_id（已是 draft_id 则跳过）
SET @rev_has_draft := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_article_revision' AND COLUMN_NAME = 'draft_id'
);
SET @rev_has_article := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_article_revision' AND COLUMN_NAME = 'article_id'
);
SET @sql := IF(@rev_has_draft = 0 AND @rev_has_article > 0,
  'ALTER TABLE `geo_article_revision` CHANGE COLUMN `article_id` `draft_id` bigint NOT NULL COMMENT ''草稿编号''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 内容库：补充草稿溯源字段
SET @col := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_article' AND COLUMN_NAME = 'draft_id'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE `geo_article` ADD COLUMN `draft_id` bigint NULL DEFAULT NULL COMMENT ''来源草稿编号'' AFTER `task_id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_article' AND COLUMN_NAME = 'published_revision_id'
);
SET @sql := IF(@col = 0,
  'ALTER TABLE `geo_article` ADD COLUMN `published_revision_id` bigint NULL DEFAULT NULL COMMENT ''发布时对应的草稿修订编号'' AFTER `draft_id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 任务运行记录：article_id → draft_id
SET @run_has_draft := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_task_run' AND COLUMN_NAME = 'draft_id'
);
SET @run_has_article := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_task_run' AND COLUMN_NAME = 'article_id'
);
SET @sql := IF(@run_has_draft = 0 AND @run_has_article > 0,
  'ALTER TABLE `geo_task_run` CHANGE COLUMN `article_id` `draft_id` bigint NULL DEFAULT NULL COMMENT ''生成的草稿编号''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 历史 pending 文章迁入草稿池（同 id），并从内容库软删
INSERT INTO `geo_article_draft` (
  `id`, `task_id`, `title_id`, `aimonitor_project_id`, `category_id`, `author_id`,
  `title`, `slug`, `excerpt`, `content`, `keywords`, `meta_description`, `cover_image`, `language`,
  `library_article_id`, `published_revision_id`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`
)
SELECT
  a.`id`, a.`task_id`, a.`title_id`, a.`aimonitor_project_id`, a.`category_id`, a.`author_id`,
  a.`title`, a.`slug`, a.`excerpt`, a.`content`, a.`keywords`, a.`meta_description`, a.`cover_image`, a.`language`,
  NULL, NULL,
  a.`creator`, a.`create_time`, a.`updater`, a.`update_time`, a.`deleted`, a.`tenant_id`
FROM `geo_article` a
WHERE a.`deleted` = b'0'
  AND a.`trashed` = b'0'
  AND IFNULL(a.`review_status`, 'pending') <> 'approved'
  AND NOT EXISTS (SELECT 1 FROM `geo_article_draft` d WHERE d.`id` = a.`id`);

UPDATE `geo_article` a
SET a.`deleted` = b'1', a.`updater` = '1', a.`update_time` = NOW()
WHERE a.`deleted` = b'0'
  AND a.`trashed` = b'0'
  AND IFNULL(a.`review_status`, 'pending') <> 'approved'
  AND EXISTS (SELECT 1 FROM `geo_article_draft` d WHERE d.`id` = a.`id`);

-- 内容库来源口径：task → ai（已定稿保留）
UPDATE `geo_article`
SET `content_origin` = 'ai', `updater` = '1', `update_time` = NOW()
WHERE `content_origin` = 'task' AND `deleted` = b'0';

UPDATE `geo_article`
SET `review_status` = 'approved', `updater` = '1', `update_time` = NOW()
WHERE `deleted` = b'0' AND `trashed` = b'0' AND IFNULL(`review_status`, '') <> 'approved';
