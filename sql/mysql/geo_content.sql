-- GEO content: AI collection (url-import) + asset management materials. Custom — not product seed.
-- Tenant-shared tables (same as geo_site). Idempotent.
SET NAMES utf8mb4;

-- ========== AI models / prompts ==========
CREATE TABLE IF NOT EXISTS `geo_ai_model` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(128) NOT NULL DEFAULT '' COMMENT 'Display name',
  `model_id` varchar(128) NOT NULL DEFAULT '' COMMENT 'Provider model id',
  `model_type` varchar(32) NOT NULL DEFAULT 'chat' COMMENT 'chat/embedding',
  `api_url` varchar(512) NOT NULL DEFAULT '' COMMENT 'OpenAI-compatible base URL',
  `api_key` varchar(1024) NOT NULL DEFAULT '' COMMENT 'API key (stored encrypted/plain for tenant)',
  `failover_priority` int NOT NULL DEFAULT 100 COMMENT 'Lower runs first',
  `max_tokens` int NULL DEFAULT NULL COMMENT 'Max tokens',
  `status` varchar(32) NOT NULL DEFAULT 'active' COMMENT 'active/inactive',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_ai_model_tenant_type` (`tenant_id`, `model_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO AI model (tenant shared)';

CREATE TABLE IF NOT EXISTS `geo_prompt` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(128) NOT NULL DEFAULT '',
  `description` varchar(50) NOT NULL DEFAULT '' COMMENT '模板描述（50字以内）',
  `scene` varchar(64) NOT NULL DEFAULT 'general' COMMENT 'general/url_import/task',
  `content` mediumtext NOT NULL COMMENT 'Prompt body',
  `status` varchar(32) NOT NULL DEFAULT 'active',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_prompt_tenant` (`tenant_id`, `scene`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO prompt (tenant shared)';

-- ========== URL import ==========
CREATE TABLE IF NOT EXISTS `geo_url_import_job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `source_mode` varchar(16) NOT NULL DEFAULT 'url' COMMENT 'url/pasted',
  `url` varchar(2048) NOT NULL DEFAULT '',
  `normalized_url` varchar(2048) NOT NULL DEFAULT '',
  `source_domain` varchar(255) NOT NULL DEFAULT '',
  `pasted_content` longtext NULL,
  `project_name` varchar(128) NOT NULL DEFAULT '',
  `source_label` varchar(128) NOT NULL DEFAULT '',
  `notes` varchar(1000) NOT NULL DEFAULT '',
  `outputs_json` varchar(255) NOT NULL DEFAULT '["knowledge","keywords","titles"]',
  `status` varchar(32) NOT NULL DEFAULT 'queued' COMMENT 'queued/running/completed/failed',
  `current_step` varchar(50) NOT NULL DEFAULT 'queued',
  `progress_percent` int NOT NULL DEFAULT 0,
  `options_json` longtext NULL,
  `result_json` longtext NULL,
  `error_message` text NULL,
  `started_at` datetime NULL,
  `finished_at` datetime NULL,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_url_import_tenant_status` (`tenant_id`, `status`),
  INDEX `idx_geo_url_import_tenant_time` (`tenant_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO URL import job (tenant shared)';

CREATE TABLE IF NOT EXISTS `geo_url_import_job_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `job_id` bigint NOT NULL,
  `step` varchar(50) NOT NULL DEFAULT 'queued',
  `level` varchar(20) NOT NULL DEFAULT 'info',
  `message` text NOT NULL,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_url_import_log_job` (`tenant_id`, `job_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO URL import job log';

-- ========== Keyword / Title ==========
CREATE TABLE IF NOT EXISTS `geo_keyword_library` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) NOT NULL DEFAULT '',
  `description` varchar(512) NOT NULL DEFAULT '',
  `source` varchar(32) NOT NULL DEFAULT 'manual' COMMENT 'Source: manual/url_import/pasted_import',
  `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT 'Bound AI monitoring project ID',
  `keyword_count` int NOT NULL DEFAULT 0,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_kw_lib_tenant` (`tenant_id`, `id`),
  INDEX `idx_geo_kw_lib_project` (`tenant_id`, `aimonitor_project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO keyword library (tenant shared)';

-- Idempotent upgrade: add source column if missing
SET @source_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_keyword_library' AND COLUMN_NAME = 'source'
);
SET @sql := IF(@source_col_exists = 0,
  'ALTER TABLE `geo_keyword_library` ADD COLUMN `source` varchar(32) NOT NULL DEFAULT ''manual'' COMMENT ''Source: manual/url_import/pasted_import'' AFTER `description`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Idempotent upgrade: add aimonitor_project_id column & index if missing
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_keyword_library' AND COLUMN_NAME = 'aimonitor_project_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `geo_keyword_library` ADD COLUMN `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT ''Bound AI monitoring project ID'' AFTER `description`, ADD INDEX `idx_geo_kw_lib_project` (`tenant_id`, `aimonitor_project_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `geo_keyword` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `library_id` bigint NOT NULL,
  `name` varchar(255) NOT NULL DEFAULT '',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_kw_lib` (`tenant_id`, `library_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO keyword item';

CREATE TABLE IF NOT EXISTS `geo_title_library` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) NOT NULL DEFAULT '',
  `description` varchar(512) NOT NULL DEFAULT '',
  `source` varchar(32) NOT NULL DEFAULT 'manual' COMMENT 'Source: manual/url_import/pasted_import',
  `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT 'Bound AI monitoring project ID',
  `title_count` int NOT NULL DEFAULT 0,
  `keyword_library_id` bigint NULL DEFAULT NULL,
  `is_ai_generated` bit(1) NOT NULL DEFAULT b'0',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_title_lib_tenant` (`tenant_id`, `id`),
  INDEX `idx_geo_title_lib_project` (`tenant_id`, `aimonitor_project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO title library (tenant shared)';

-- Idempotent upgrade: add source column on geo_title_library if missing
SET @title_source_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_title_library' AND COLUMN_NAME = 'source'
);
SET @sql := IF(@title_source_col_exists = 0,
  'ALTER TABLE `geo_title_library` ADD COLUMN `source` varchar(32) NOT NULL DEFAULT ''manual'' COMMENT ''Source: manual/url_import/pasted_import'' AFTER `description`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Idempotent upgrade: add aimonitor_project_id column & index on geo_title_library if missing
SET @title_proj_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_title_library' AND COLUMN_NAME = 'aimonitor_project_id'
);
SET @sql := IF(@title_proj_col_exists = 0,
  'ALTER TABLE `geo_title_library` ADD COLUMN `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT ''Bound AI monitoring project ID'' AFTER `description`, ADD INDEX `idx_geo_title_lib_project` (`tenant_id`, `aimonitor_project_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `geo_title` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `library_id` bigint NOT NULL,
  `title` varchar(512) NOT NULL DEFAULT '',
  `is_ai_generated` bit(1) NOT NULL DEFAULT b'0',
  `template_type` varchar(32) NULL DEFAULT NULL COMMENT 'Template type: common_question',
  `template_key` varchar(64) NULL DEFAULT NULL COMMENT 'Question template key',
  `keyword` varchar(255) NULL DEFAULT NULL COMMENT 'Source keyword text',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_title_lib` (`tenant_id`, `library_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO title item';

-- Idempotent upgrade: add template_type/template_key/keyword columns on geo_title if missing
SET @has_title_tpl_type = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_title' AND COLUMN_NAME = 'template_type'
);
SET @sql_title_tpl_type = IF(@has_title_tpl_type = 0,
  'ALTER TABLE `geo_title` ADD COLUMN `template_type` varchar(32) NULL DEFAULT NULL COMMENT ''Template type: common_question'' AFTER `is_ai_generated`, ADD COLUMN `template_key` varchar(64) NULL DEFAULT NULL COMMENT ''Question template key'' AFTER `template_type`, ADD COLUMN `keyword` varchar(255) NULL DEFAULT NULL COMMENT ''Source keyword text'' AFTER `template_key`',
  'SELECT 1'
);
PREPARE stmt FROM @sql_title_tpl_type;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `geo_question_template` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL DEFAULT '',
  `category` varchar(32) NOT NULL DEFAULT 'custom',
  `pattern` varchar(500) NOT NULL DEFAULT '',
  `sort_order` int NOT NULL DEFAULT 0,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_q_tpl_tenant` (`tenant_id`, `sort_order`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO custom question template';

CREATE TABLE IF NOT EXISTS `geo_question_phrase` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type` varchar(32) NOT NULL DEFAULT '',
  `value` varchar(100) NOT NULL DEFAULT '',
  `sort_order` int NOT NULL DEFAULT 0,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_q_phrase_tenant` (`tenant_id`, `type`, `sort_order`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO question generation phrase';

-- ========== Knowledge ==========
CREATE TABLE IF NOT EXISTS `geo_knowledge_base` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL DEFAULT '',
  `description` varchar(512) NOT NULL DEFAULT '',
  `content` longtext NULL,
  `file_type` varchar(32) NOT NULL DEFAULT 'markdown' COMMENT 'markdown/word/text',
  `aimonitor_project_id` bigint NULL DEFAULT NULL COMMENT '关联 AI 监测项目编号',
  `algorithm_knowledge_base_id` bigint NULL DEFAULT NULL COMMENT 'fz-content 算法知识库编号',
  `source_name` varchar(255) NOT NULL DEFAULT '',
  `source_url` varchar(1024) NOT NULL DEFAULT '',
  `source_type` varchar(64) NOT NULL DEFAULT 'manual',
  `review_status` varchar(32) NOT NULL DEFAULT 'reviewed' COMMENT 'reviewed/unreviewed',
  `risk_level` varchar(32) NOT NULL DEFAULT 'low',
  `character_count` int NOT NULL DEFAULT 0,
  `word_count` int NOT NULL DEFAULT 0,
  `chunk_count` int NOT NULL DEFAULT 0,
  `vectorized_chunk_count` int NOT NULL DEFAULT 0,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_kb_tenant` (`tenant_id`, `id`),
  INDEX `idx_geo_kb_project` (`tenant_id`, `aimonitor_project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO knowledge base (tenant shared)';

CREATE TABLE IF NOT EXISTS `geo_knowledge_chunk` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `knowledge_base_id` bigint NOT NULL,
  `chunk_index` int NOT NULL DEFAULT 0,
  `chunk_title` varchar(255) NOT NULL DEFAULT '',
  `section_path` varchar(512) NOT NULL DEFAULT '',
  `chunk_strategy` varchar(64) NOT NULL DEFAULT 'structured_rule',
  `token_count` int NOT NULL DEFAULT 0,
  `content` mediumtext NOT NULL,
  `embedding_model_id` bigint NULL DEFAULT NULL,
  `embedding_dimensions` int NOT NULL DEFAULT 0,
  `embedding_json` mediumtext NULL,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_chunk_kb` (`tenant_id`, `knowledge_base_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO knowledge chunk';

CREATE TABLE IF NOT EXISTS `geo_enterprise_knowledge` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL DEFAULT '',
  `description` varchar(512) NOT NULL DEFAULT '',
  `status` varchar(32) NOT NULL DEFAULT 'draft' COMMENT 'draft/queued/processing/reviewing/published/failed',
  `draft_content` longtext NULL,
  `algorithm_project_id` bigint NULL DEFAULT NULL COMMENT 'fz-content 算法项目编号',
  `structured_json` longtext NULL COMMENT '结构化生成进度 JSON',
  `validation_json` longtext NULL COMMENT '合规校验结果 JSON',
  `sources_count` int NOT NULL DEFAULT 0 COMMENT '原始资料份数',
  `revisions_count` int NOT NULL DEFAULT 0 COMMENT '修订版本数',
  `published_knowledge_base_id` bigint NULL DEFAULT NULL,
  `ai_model_id` bigint NULL DEFAULT NULL,
  `error_message` varchar(1000) NOT NULL DEFAULT '',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_ek_tenant` (`tenant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO material preparation project (tenant shared)';

CREATE TABLE IF NOT EXISTS `geo_enterprise_knowledge_source` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `original_name` varchar(255) NOT NULL DEFAULT '',
  `file_type` varchar(32) NOT NULL DEFAULT 'text',
  `character_count` int NOT NULL DEFAULT 0,
  `content` longtext NULL,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_ek_source_proj` (`tenant_id`, `project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO enterprise knowledge source';

CREATE TABLE IF NOT EXISTS `geo_enterprise_knowledge_revision` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `project_id` bigint NOT NULL,
  `source` varchar(32) NOT NULL DEFAULT 'manual' COMMENT 'ai_generate/manual/restore/publish',
  `summary` varchar(255) NOT NULL DEFAULT '',
  `content` longtext NULL,
  `published_to_library` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否标注为已发布到知识库的版本',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_ek_rev_proj` (`tenant_id`, `project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO enterprise knowledge revision';

-- 存量库补列（幂等）
SET @ek_rev_pub_col := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'geo_enterprise_knowledge_revision'
    AND COLUMN_NAME = 'published_to_library'
);
SET @ek_rev_pub_sql := IF(
  @ek_rev_pub_col = 0,
  'ALTER TABLE `geo_enterprise_knowledge_revision` ADD COLUMN `published_to_library` bit(1) NOT NULL DEFAULT b''0'' COMMENT ''是否标注为已发布到知识库的版本'' AFTER `content`',
  'SELECT 1'
);
PREPARE ek_rev_pub_stmt FROM @ek_rev_pub_sql;
EXECUTE ek_rev_pub_stmt;
DEALLOCATE PREPARE ek_rev_pub_stmt;

-- ========== Image / Author ==========
CREATE TABLE IF NOT EXISTS `geo_image_library` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) NOT NULL DEFAULT '',
  `description` varchar(512) NOT NULL DEFAULT '',
  `image_count` int NOT NULL DEFAULT 0,
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_img_lib_tenant` (`tenant_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO image library';

CREATE TABLE IF NOT EXISTS `geo_image` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `library_id` bigint NOT NULL,
  `name` varchar(255) NOT NULL DEFAULT '',
  `url` varchar(1024) NOT NULL DEFAULT '',
  `mime_type` varchar(128) NOT NULL DEFAULT '',
  `file_size` bigint NOT NULL DEFAULT 0,
  `width` int NOT NULL DEFAULT 0 COMMENT '图片宽度（px）',
  `height` int NOT NULL DEFAULT 0 COMMENT '图片高度（px）',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_img_lib` (`tenant_id`, `library_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO image item';

-- Idempotent upgrade: add width/height columns on geo_image if missing
SET @img_width_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_image' AND COLUMN_NAME = 'width'
);
SET @sql := IF(@img_width_col_exists = 0,
  'ALTER TABLE `geo_image` ADD COLUMN `width` int NOT NULL DEFAULT 0 COMMENT ''Image width (px)'' AFTER `file_size`, ADD COLUMN `height` int NOT NULL DEFAULT 0 COMMENT ''Image height (px)'' AFTER `width`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `geo_author` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) NOT NULL DEFAULT '',
  `bio` varchar(2000) NOT NULL DEFAULT '',
  `email` varchar(128) NOT NULL DEFAULT '',
  `avatar` varchar(512) NOT NULL DEFAULT '',
  `website` varchar(512) NOT NULL DEFAULT '',
  `social_links` varchar(1000) NOT NULL DEFAULT '' COMMENT 'Social links',
  `creator` varchar(64) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) NOT NULL DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_geo_author_tenant` (`tenant_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='GEO author';

-- Idempotent upgrade: add social_links column on geo_author if missing
SET @author_social_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'geo_author' AND COLUMN_NAME = 'social_links'
);
SET @sql := IF(@author_social_col_exists = 0,
  'ALTER TABLE `geo_author` ADD COLUMN `social_links` varchar(1000) NOT NULL DEFAULT '''' COMMENT ''Social links'' AFTER `website`',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========== Button menus (parent: AI Collection 13170 / Asset Management 13146) ==========
DELETE FROM system_role_menu WHERE menu_id BETWEEN 13200 AND 13239;
DELETE FROM system_menu WHERE id BETWEEN 13200 AND 13239;

INSERT INTO `system_menu`
(`id`,`name`,`permission`,`type`,`sort`,`parent_id`,`path`,`icon`,`component`,`component_name`,`status`,`visible`,`keep_alive`,`always_show`,`creator`,`create_time`,`updater`,`update_time`,`deleted`)
VALUES
(13200,'Create URL Import','geo:url-import:create',3,1,13170,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13201,'Update URL Import','geo:url-import:update',3,2,13170,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13202,'Delete URL Import','geo:url-import:delete',3,3,13170,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13203,'Create Keyword Library','geo:keyword:create',3,1,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13204,'Update Keyword Library','geo:keyword:update',3,2,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13205,'Delete Keyword Library','geo:keyword:delete',3,3,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13206,'Create Title Library','geo:title:create',3,4,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13207,'Update Title Library','geo:title:update',3,5,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13208,'Delete Title Library','geo:title:delete',3,6,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13209,'Create Knowledge Base','geo:knowledge:create',3,7,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13210,'Update Knowledge Base','geo:knowledge:update',3,8,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13211,'Delete Knowledge Base','geo:knowledge:delete',3,9,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13212,'Create Image Library','geo:image:create',3,10,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13213,'Update Image Library','geo:image:update',3,11,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13214,'Delete Image Library','geo:image:delete',3,12,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13215,'Create Author','geo:author:create',3,13,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13216,'Update Author','geo:author:update',3,14,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13217,'Delete Author','geo:author:delete',3,15,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13218,'Create Enterprise Knowledge','geo:enterprise-knowledge:create',3,16,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13219,'Update Enterprise Knowledge','geo:enterprise-knowledge:update',3,17,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13220,'Delete Enterprise Knowledge','geo:enterprise-knowledge:delete',3,18,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13221,'Create AI Model','geo:ai-model:create',3,19,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13222,'Update AI Model','geo:ai-model:update',3,20,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13223,'Delete AI Model','geo:ai-model:delete',3,21,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13224,'Create Prompt','geo:prompt:create',3,22,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13225,'Update Prompt','geo:prompt:update',3,23,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0'),
(13226,'Delete Prompt','geo:prompt:delete',3,24,13146,'','','','',0,b'1',b'1',b'1','1',NOW(),'1',NOW(),b'0');

UPDATE `system_menu` SET `permission`='geo:url-import:query', `updater`='1', `update_time`=NOW() WHERE `id`=13170;
UPDATE `system_menu` SET `permission`='geo:material:query', `updater`='1', `update_time`=NOW() WHERE `id`=13146;

-- Append button ids into Standard package when missing (idempotent)
UPDATE system_tenant_package
SET menu_ids = CONCAT(TRIM(TRAILING ']' FROM menu_ids),
  ',13200,13201,13202,13203,13204,13205,13206,13207,13208,13209,13210,13211,13212,13213,13214,13215,13216,13217,13218,13219,13220,13221,13222,13223,13224,13225,13226]'),
    updater = '1', update_time = NOW()
WHERE id = 100 AND menu_ids NOT LIKE '%13200%';

-- 有 GEO 内容目录的角色：补资产概览 / AI 生成页 + 按钮权限
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT DISTINCT rm.role_id, m.id, '1', NOW(), '1', NOW(), b'0', rm.tenant_id
FROM system_role_menu rm
CROSS JOIN (
  SELECT 13146 AS id UNION SELECT 13170
  UNION SELECT 13200 UNION SELECT 13201 UNION SELECT 13202 UNION SELECT 13203 UNION SELECT 13204 UNION SELECT 13205
  UNION SELECT 13206 UNION SELECT 13207 UNION SELECT 13208 UNION SELECT 13209 UNION SELECT 13210 UNION SELECT 13211
  UNION SELECT 13212 UNION SELECT 13213 UNION SELECT 13214 UNION SELECT 13215 UNION SELECT 13216 UNION SELECT 13217
  UNION SELECT 13218 UNION SELECT 13219 UNION SELECT 13220 UNION SELECT 13221 UNION SELECT 13222 UNION SELECT 13223
  UNION SELECT 13224 UNION SELECT 13225 UNION SELECT 13226
) m
WHERE rm.menu_id = 12943 AND rm.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu x
    WHERE x.role_id = rm.role_id AND x.menu_id = m.id AND x.tenant_id = rm.tenant_id AND x.deleted = b'0'
  );
