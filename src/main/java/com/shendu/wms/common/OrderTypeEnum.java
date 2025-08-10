package com.shendu.wms.common;

import lombok.Getter;

/**
 * @author shaowei
 * @date 2025/8/6 15:33
 * @Description
 */
@Getter
public enum OrderTypeEnum {
    INBOUND(1, "入库单"),
    OUTBOUND(2, "出库单"),
    MOVE(3, "移位单"),
    INVENTORY(4, "盘点单"),
    OTHER(5, "其他");

    // 枚举实现...

    OrderTypeEnum(int code, String value) {
    }

    private int code;
    private String value;
}