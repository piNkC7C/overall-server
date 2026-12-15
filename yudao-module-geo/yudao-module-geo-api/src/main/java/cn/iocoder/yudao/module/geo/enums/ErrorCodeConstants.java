package cn.iocoder.yudao.module.geo.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * GEO 错误码，使用 1-072-000-000 段。
 * <p>英文 message + {@code ErrorCodeI18n} + glossary。
 */
public interface ErrorCodeConstants {

    ErrorCode SITE_NOT_EXISTS = new ErrorCode(1_072_000_000, "Site was not found.");
    ErrorCode SITE_NAME_DUPLICATE = new ErrorCode(1_072_000_001, "A site with this name already exists.");

    ErrorCode PROMPT_NOT_EXISTS = new ErrorCode(1_072_001_010, "Prompt was not found.");
    ErrorCode PROMPT_IN_USE = new ErrorCode(1_072_001_011, "Cannot delete this template because {} task(s) are using it.");

    ErrorCode URL_IMPORT_NOT_EXISTS = new ErrorCode(1_072_002_000, "URL import job was not found.");
    ErrorCode URL_IMPORT_INVALID_URL = new ErrorCode(1_072_002_001, "The URL is invalid or not allowed.");
    ErrorCode URL_IMPORT_NOT_READY = new ErrorCode(1_072_002_002, "The collection job is not ready to publish assets.");
    ErrorCode URL_IMPORT_COMMIT_FAILED = new ErrorCode(1_072_002_003, "Failed to publish assets from the collection.");
    ErrorCode URL_IMPORT_ALGORITHM_NOT_CONFIGURED = new ErrorCode(1_072_002_004, "AI collection algorithm service is not configured.");
    ErrorCode URL_IMPORT_ALGORITHM_CALL_FAILED = new ErrorCode(1_072_002_005, "Failed to call AI collection algorithm service.");
    ErrorCode URL_IMPORT_PASTED_CONTENT_REQUIRED = new ErrorCode(1_072_002_006, "Pasted content is required.");

    ErrorCode KEYWORD_LIBRARY_NOT_EXISTS = new ErrorCode(1_072_003_000, "Keyword library was not found.");
    ErrorCode KEYWORD_NOT_EXISTS = new ErrorCode(1_072_003_001, "Keyword was not found.");
    ErrorCode TITLE_LIBRARY_NOT_EXISTS = new ErrorCode(1_072_003_010, "Title library was not found.");
    ErrorCode TITLE_NOT_EXISTS = new ErrorCode(1_072_003_011, "Title was not found.");
    ErrorCode KNOWLEDGE_NOT_EXISTS = new ErrorCode(1_072_003_020, "Knowledge base was not found.");
    ErrorCode KNOWLEDGE_SOURCE_REQUIRED = new ErrorCode(1_072_003_021, "Upload at least one file or enter knowledge content.");
    ErrorCode KNOWLEDGE_TOO_MANY_FILES = new ErrorCode(1_072_003_022, "You can upload up to 10 files at a time.");
    ErrorCode KNOWLEDGE_CONTENT_REQUIRED = new ErrorCode(1_072_003_023, "Knowledge content is required.");
    ErrorCode KNOWLEDGE_ALGORITHM_NOT_CONFIGURED = new ErrorCode(1_072_003_024, "Knowledge base algorithm service is not configured.");
    ErrorCode KNOWLEDGE_ALGORITHM_CALL_FAILED = new ErrorCode(1_072_003_025, "Failed to call knowledge base algorithm service.");
    ErrorCode KNOWLEDGE_QUERY_REQUIRED = new ErrorCode(1_072_003_026, "Please enter a retrieval query.");
    ErrorCode IMAGE_LIBRARY_NOT_EXISTS = new ErrorCode(1_072_003_030, "Image library was not found.");
    ErrorCode IMAGE_NOT_EXISTS = new ErrorCode(1_072_003_031, "Image was not found.");
    ErrorCode AUTHOR_NOT_EXISTS = new ErrorCode(1_072_003_040, "Author was not found.");
    ErrorCode ENTERPRISE_KNOWLEDGE_NOT_EXISTS = new ErrorCode(1_072_003_050, "Material preparation project was not found.");
    ErrorCode ENTERPRISE_KNOWLEDGE_EMPTY = new ErrorCode(1_072_003_051, "Draft content is empty.");
    ErrorCode ENTERPRISE_KNOWLEDGE_SOURCE_REQUIRED = new ErrorCode(1_072_003_052, "Upload at least one file or enter supplemental text.");
    ErrorCode ENTERPRISE_KNOWLEDGE_TOO_MANY_FILES = new ErrorCode(1_072_003_053, "You can upload up to 10 files at a time.");
    ErrorCode ENTERPRISE_KNOWLEDGE_ALGORITHM_NOT_CONFIGURED = new ErrorCode(1_072_003_054, "Material preparation algorithm service is not configured.");
    ErrorCode ENTERPRISE_KNOWLEDGE_ALGORITHM_CALL_FAILED = new ErrorCode(1_072_003_055, "Failed to call material preparation algorithm service.");
    ErrorCode ENTERPRISE_KNOWLEDGE_IMAGE_REQUIRED = new ErrorCode(1_072_003_056, "Please select an image to upload.");
    ErrorCode ENTERPRISE_KNOWLEDGE_REVISION_NOT_EXISTS = new ErrorCode(1_072_003_057, "Material preparation revision was not found.");

    ErrorCode AI_TITLE_ALGORITHM_NOT_CONFIGURED = new ErrorCode(1_072_003_060, "AI title generation algorithm service is not configured.");
    ErrorCode AI_TITLE_ALGORITHM_CALL_FAILED = new ErrorCode(1_072_003_061, "Failed to call AI title generation algorithm service.");

    // ========== 内容生产任务 1-072-004-000 ==========
    ErrorCode TASK_NOT_EXISTS = new ErrorCode(1_072_004_000, "Content production task was not found.");
    ErrorCode TASK_TITLE_LIBRARY_EMPTY = new ErrorCode(1_072_004_001, "No available titles left in the selected title library.");
    ErrorCode TASK_ARTICLE_LIMIT_REACHED = new ErrorCode(1_072_004_002, "This task has reached its article generation limit.");
    ErrorCode TASK_DRAFT_LIMIT_REACHED = new ErrorCode(1_072_004_003, "This task has reached its draft pool limit. Publish existing drafts to the content library first.");
    ErrorCode TASK_ALREADY_RUNNING = new ErrorCode(1_072_004_004, "This task is already generating an article.");
    ErrorCode TASK_ALGORITHM_NOT_CONFIGURED = new ErrorCode(1_072_004_005, "Content generation algorithm service is not configured.");
    ErrorCode TASK_ALGORITHM_CALL_FAILED = new ErrorCode(1_072_004_006, "Failed to call content generation algorithm service.");
    ErrorCode TASK_TOO_MANY_KNOWLEDGE_BASES = new ErrorCode(1_072_004_007, "You can bind up to 5 knowledge bases per task.");

    // ========== 内容库文章 / 草稿池 1-072-005-000 ==========
    ErrorCode ARTICLE_NOT_EXISTS = new ErrorCode(1_072_005_000, "Article was not found.");
    ErrorCode ARTICLE_NOT_APPROVED = new ErrorCode(1_072_005_001, "Only finalized articles can be published.");
    ErrorCode ARTICLE_IN_TRASH = new ErrorCode(1_072_005_002, "Article is in the trash.");
    ErrorCode ARTICLE_NOT_IN_TRASH = new ErrorCode(1_072_005_003, "Article is not in the trash.");
    ErrorCode ARTICLE_PUBLISH_CHANNEL_NOT_READY = new ErrorCode(1_072_005_004, "Social account publishing is not available yet.");
    ErrorCode ARTICLE_WECHAT_HTML_FAILED = new ErrorCode(1_072_005_012, "Failed to export WeChat HTML.");
    ErrorCode ARTICLE_REVISION_NOT_EXISTS = new ErrorCode(1_072_005_013, "Article revision was not found.");
    ErrorCode ARTICLE_DRAFT_NOT_EXISTS = new ErrorCode(1_072_005_014, "Draft was not found.");

    // ========== 发布源 1-072-006-000 ==========
    ErrorCode CHANNEL_NOT_EXISTS = new ErrorCode(1_072_006_000, "Publish source was not found.");
    ErrorCode CHANNEL_NAME_DUPLICATE = new ErrorCode(1_072_006_001, "A publish source with this name already exists.");
    ErrorCode CHANNEL_METHOD_LOCKED = new ErrorCode(1_072_006_002, "Publish method cannot be changed after creation.");
    ErrorCode CHANNEL_SECRET_REQUIRED = new ErrorCode(1_072_006_003, "A credential is required for this publish source.");
    ErrorCode CHANNEL_PLATFORM_URL_REQUIRED = new ErrorCode(1_072_006_004, "Platform URL is required.");

    // ========== 发布任务 / 发布源绑定 / 社媒账号 1-072-007-000 ==========
    ErrorCode PUBLISH_JOB_NOT_EXISTS = new ErrorCode(1_072_007_000, "Publish job was not found.");
    ErrorCode PUBLISH_JOB_NO_SOURCES = new ErrorCode(1_072_007_001, "Configure at least one publish source first.");
    ErrorCode PUBLISH_JOB_NO_ARTICLES = new ErrorCode(1_072_007_002, "Select at least one article.");
    ErrorCode PUBLISH_JOB_ALREADY_SUCCEEDED = new ErrorCode(1_072_007_003, "This article was already published successfully.");
    ErrorCode PUBLISH_JOB_IN_PROGRESS = new ErrorCode(1_072_007_004, "A publish job for this article is already in progress.");
    ErrorCode PUBLISH_JOB_NOT_FAILED = new ErrorCode(1_072_007_005, "Only failed publish jobs can be retried.");
    ErrorCode PUBLISH_JOB_TARGET_INVALID = new ErrorCode(1_072_007_006, "One or more publish sources are invalid.");
    ErrorCode SOCIAL_ACCOUNT_NOT_EXISTS = new ErrorCode(1_072_007_007, "Social account was not found.");

}
