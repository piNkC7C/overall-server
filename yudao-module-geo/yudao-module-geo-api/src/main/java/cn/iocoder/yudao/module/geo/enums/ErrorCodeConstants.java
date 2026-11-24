package cn.iocoder.yudao.module.geo.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * GEO 错误码，使用 1-072-000-000 段。
 */
public interface ErrorCodeConstants {

    ErrorCode SITE_NOT_EXISTS = new ErrorCode(1_072_000_000, "Site was not found.");
    ErrorCode SITE_NAME_DUPLICATE = new ErrorCode(1_072_000_001, "A site with this name already exists.");

}
