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

    ErrorCode URL_IMPORT_NOT_EXISTS = new ErrorCode(1_072_002_000, "URL import job was not found.");
    ErrorCode URL_IMPORT_INVALID_URL = new ErrorCode(1_072_002_001, "The URL is invalid or not allowed.");
    ErrorCode URL_IMPORT_NOT_READY = new ErrorCode(1_072_002_002, "The import job is not ready to commit.");
    ErrorCode URL_IMPORT_COMMIT_FAILED = new ErrorCode(1_072_002_003, "Failed to commit import results.");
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

    ErrorCode AI_TITLE_ALGORITHM_NOT_CONFIGURED = new ErrorCode(1_072_003_060, "AI title generation algorithm service is not configured.");
    ErrorCode AI_TITLE_ALGORITHM_CALL_FAILED = new ErrorCode(1_072_003_061, "Failed to call AI title generation algorithm service.");

}
