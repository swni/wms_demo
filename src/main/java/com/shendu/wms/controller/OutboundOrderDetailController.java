package com.shendu.wms.controller;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.OutboundOrderDetail;
import com.shendu.wms.service.OutboundOrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 出库单明细表Controller
 */
@RestController
@RequestMapping("/api/outbound-order-detail")
public class OutboundOrderDetailController {

    @Autowired
    private OutboundOrderDetailService outboundOrderDetailService;

    /**
     * 根据出库单ID获取明细列表
     */
    @GetMapping("/order/{orderId}")
    public Result<List<OutboundOrderDetail>> getDetailsByOrderId(@PathVariable Integer orderId) {
        return outboundOrderDetailService.getDetailsByOrderId(orderId);
    }

    /**
     * 添加出库单明细
     */
    @PostMapping
    public Result<OutboundOrderDetail> addDetail(@RequestBody OutboundOrderDetail detail) {
        return outboundOrderDetailService.addDetail(detail);
    }

    /**
     * 批量添加出库单明细
     */
    @PostMapping("/batch")
    public Result<Boolean> batchAddDetails(@RequestBody List<OutboundOrderDetail> details) {
        return outboundOrderDetailService.batchAddDetails(details);
    }

    /**
     * 更新出库单明细
     */
    @PutMapping
    public Result<OutboundOrderDetail> updateDetail(@RequestBody OutboundOrderDetail detail) {
        return outboundOrderDetailService.updateDetail(detail);
    }

    /**
     * 删除出库单明细
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteDetail(@PathVariable Integer id) {
        return outboundOrderDetailService.deleteDetail(id);
    }

    /**
     * 根据逻辑仓库ID和SKU查询明细
     */
    @GetMapping("/logic-repo/{logicRepositoryId}/sku/{sku}")
    public Result<List<OutboundOrderDetail>> getDetailsByLogicRepoAndSku(
            @PathVariable Integer logicRepositoryId,
            @PathVariable String sku) {
        return outboundOrderDetailService.getDetailsByLogicRepoAndSku(logicRepositoryId, sku);
    }
}
