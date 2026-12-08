package com.clothingstore.common.exception;

/**
 * 业务错误码，httpStatus 由框架层转换为 HTTP 状态码。
 */
public enum ErrorCode {

    PARAM_INVALID(40001, 400, "参数校验失败"),
    UNAUTHORIZED(40100, 401, "未登录或登录已过期"),
    FORBIDDEN(40300, 403, "无权操作该会话"),
    QR_NOT_FOUND(40400, 404, "二维码不存在或已过期"),
    QR_STATE_CONFLICT(40901, 409, "当前状态不允许该操作"),
    QR_SCANNED_BY_OTHER(40902, 409, "二维码已被其他账号扫描"),
    TOO_MANY_REQUESTS(42900, 429, "请求过于频繁"),
    SYSTEM_ERROR(50000, 500, "系统异常");

    private final int code;
    private final int httpStatus;
    private final String message;

    ErrorCode(int code, int httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getMessage() {
        return message;
    }
}
