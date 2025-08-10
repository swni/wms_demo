package com.shendu.wms.common;

/**
 * 操作类型枚举
 */
public enum OperationType {
    ADD("ADD", "新增"),
    UPDATE("UPDATE", "更新"),
    DELETE("DELETE", "删除"),
    BATCH("BATCH", "批量操作");

    private final String code;
    private final String description;

    OperationType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
