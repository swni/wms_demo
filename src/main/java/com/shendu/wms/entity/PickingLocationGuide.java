package com.shendu.wms.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 配货库位指引实体类
 * 用于返回配货库位指引信息，包含拣货顺序和库位信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickingLocationGuide {
    /**
     * 拣货序号，用于指引拣货顺序
     */
    private Integer pickingSequence;

    /**
     * 预分配ID
     */
    private Integer preAllocationId;

    /**
     * 预占ID
     */
    private Integer preOccupationId;

    /**
     * 出库单ID
     */
    private Integer outboundOrderId;

    /**
     * 出库单明细ID
     */
    private Integer outboundOrderDetailId;

    /**
     * 出库单号
     */
    private String outboundOrderCode;

    /**
     * 商品SKU
     */
    private String sku;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 仓库ID
     */
    private Integer repositoryId;

    /**
     * 仓库名称
     */
    private String repositoryName;

    /**
     * 库位ID
     */
    private Integer locationId;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 库位名称
     */
    private String locationName;

    /**
     * 库位区域
     */
    private String locationArea;

    /**
     * 预分配数量
     */
    private Integer allocateCount;

    /**
     * 预占数量
     */
    private Integer occupyCount;

    /**
     * 已配货数量
     */
    private Integer pickedCount;

    /**
     * 待配货数量
     */
    private Integer pendingCount;

    /**
     * 指引类型：1-预占指引，2-预分配指引
     */
    private Integer guideType;

    /**
     * 状态：1-待配货，2-部分配货，3-已完成
     */
    private Integer status;
}
