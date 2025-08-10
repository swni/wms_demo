package com.shendu.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.OutboundOrderDetail;

import java.util.List;

/**
 * 出库单明细Service接口
 */
public interface OutboundOrderDetailService extends IService<OutboundOrderDetail> {

    /**
     * 根据出库单ID获取明细列表
     */
    Result<List<OutboundOrderDetail>> getDetailsByOrderId(Integer orderId);

    /**
     * 添加出库单明细
     */
    Result<OutboundOrderDetail> addDetail(OutboundOrderDetail detail);

    /**
     * 批量添加出库单明细
     */
    Result<Boolean> batchAddDetails(List<OutboundOrderDetail> details);

    /**
     * 更新出库单明细
     */
    Result<OutboundOrderDetail> updateDetail(OutboundOrderDetail detail);

    /**
     * 删除出库单明细
     */
    Result<Boolean> deleteDetail(Integer id);

    /**
     * 根据逻辑仓库ID和SKU查询明细
     */
    Result<List<OutboundOrderDetail>> getDetailsByLogicRepoAndSku(Integer logicRepositoryId, String sku);
}
