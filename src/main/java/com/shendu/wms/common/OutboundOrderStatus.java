package com.shendu.wms.common;

import lombok.Getter;

/**
 * @author shaowei
 */
@Getter
public enum OutboundOrderStatus {

    暂存(1, "暂存"),
    待审核(2, "待审核"),
    待配货(3, "待配货"),
    配货中(4, "配货中"),
    已发货(5, "已发货"),
    已取消(6, "已取消"),
    ;

    OutboundOrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private int code;
    private String desc;
}
