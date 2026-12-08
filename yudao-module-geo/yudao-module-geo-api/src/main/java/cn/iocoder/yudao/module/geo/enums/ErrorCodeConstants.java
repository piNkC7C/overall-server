package cn.iocoder.yudao.module.geo.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * GEO 错误码，使用 1-072-000-000 段。
 * <p>英文 message + {@code ErrorCodeI18n} + glossary。
 */
public interface ErrorCodeConstants {

    ErrorCode SITE_NOT_EXISTS = new ErrorCode(1_072_000_000, "Site was not found.");
    ErrorCode SITE_NAME_DUPLICATE = new ErrorCode(1_072_000_001, "A site with this name already exists.");

    ErrorCode AI_MODEL_NOT_EXISTS = new ErrorCode(1_072_001_000, "AI model was not found.");
    ErrorCode AI_MODEL_NOT_READY = new ErrorCode(1_072_001_001, "No ready chat AI model. Configure an active chat model first.");
    ErrorCode PROMPT_NOT_EXISTS = new ErrorCode(1_072_001_010, "Prompt was not found.");

    ErrorCode URL_IMPORT_NOT_EXISTS = new ErrorCode(1_072_002_000, "URL import job was not found.");
    ErrorCode URL_IMPORT_INVALID_URL = new ErrorCode(1_072_002_001, "The URL is invalid or not allowed.");
    ErrorCode URL_IMPORT_NOT_READY = new ErrorCode(1_072_002_002, "The import job is not ready to commit.");
    ErrorCode URL_IMPORT_COMMIT_FAILED = new ErrorCode(1_072_002_003, "Failed to commit import results.");

    ErrorCode KEYWORD_LIBRARY_NOT_EXISTS = new ErrorCode(1_072_003_000, "Keyword library was not found.");
    ErrorCode KEYWORD_NOT_EXISTS = new ErrorCode(1_072_003_001, "Keyword was not found.");
    ErrorCode TITLE_LIBRARY_NOT_EXISTS = new ErrorCode(1_072_003_010, "Title library was not found.");
    ErrorCode TITLE_NOT_EXISTS = new ErrorCode(1_072_003_011, "Title was not found.");
    ErrorCode KNOWLEDGE_NOT_EXISTS = new ErrorCode(1_072_003_020, "Knowledge base was not found.");
    ErrorCode IMAGE_LIBRARY_NOT_EXISTS = new ErrorCode(1_072_003_030, "Image library was not found.");
    ErrorCode IMAGE_NOT_EXISTS = new ErrorCode(1_072_003_031, "Image was not found.");
    ErrorCode AUTHOR_NOT_EXISTS = new ErrorCode(1_072_003_040, "Author was not found.");
    ErrorCode ENTERPRISE_KNOWLEDGE_NOT_EXISTS = new ErrorCode(1_072_003_050, "Enterprise knowledge project was not found.");
    ErrorCode ENTERPRISE_KNOWLEDGE_EMPTY = new ErrorCode(1_072_003_051, "Draft content is empty.");

}
