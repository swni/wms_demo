package com.shendu.wms.model.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author shaowei
 */
@Data
public class OutboundBO {
    @NotNull(message = "storageLocationId")
    private Integer storageLocationId;

    @NotBlank(message = "sku")
    private String sku;

    @NotNull(message = "count")
    private Integer count;

    @NotNull(message = "orderId")
    private Integer orderId;

    @NotBlank(message = "orderCode")
    private String orderCode;

    @NotNull(message = "orderType")
    private Integer orderType;

    @NotNull(message = "orderDetailId")
    private Integer orderDetailId;
}
