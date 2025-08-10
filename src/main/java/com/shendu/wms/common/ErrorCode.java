package com.shendu.wms.common;

public enum ErrorCode implements IErrorCode {
    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAMS_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),
    FORBIDDEN(403, "没有权限")
    ;

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
