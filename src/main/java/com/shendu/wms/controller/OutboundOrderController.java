package com.shendu.wms.controller;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.OutboundOrder;
import com.shendu.wms.model.bo.OutboundBO;
import com.shendu.wms.service.OutboundOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 出库单Controller
 */
@RestController
@RequestMapping("/api/outbound-order")
public class OutboundOrderController {

    @Autowired
    private OutboundOrderService outboundOrderService;

    /**
     * 获取所有出库单（包含明细）
     */
    @GetMapping
    public Result<List<OutboundOrder>> getAllOutboundOrders() {
        return outboundOrderService.getAllOutboundOrders();
    }

    /**
     * 根据ID获取出库单（包含明细）
     */
    @GetMapping("/{id}")
    public Result<OutboundOrder> getOutboundOrderById(@PathVariable Integer id) {
        return outboundOrderService.getOutboundOrderById(id);
    }

    /**
     * 根据订单号获取出库单（包含明细）
     */
    @GetMapping("/code/{orderCode}")
    public Result<OutboundOrder> getOutboundOrderByCode(@PathVariable String orderCode) {
        return outboundOrderService.getOutboundOrderByCode(orderCode);
    }

    /**
     * 根据仓库ID和状态获取出库单列表
     */
    @GetMapping("/repository/{repositoryId}/status/{status}")
    public Result<List<OutboundOrder>> getOutboundOrdersByRepositoryAndStatus(
            @PathVariable Integer repositoryId,
            @PathVariable Integer status) {
        return outboundOrderService.getOutboundOrdersByRepositoryAndStatus(repositoryId, status);
    }

    /**
     * 创建出库单（可包含明细）
     * 请求体示例:
     * {
     *   "repositoryId": 1,
     *   "lockMode": 1,
     *   "status": 1,
     *   "details": [
     *     {
     *       "logicRepositoryId": 1,
     *       "productId": 1,
     *       "sku": "PROD001#500ml/瓶",
     *       "requiredCount": 10
     *     }
     *   ]
     * }
     */
    @PostMapping
    public Result<OutboundOrder> createOutboundOrder(@RequestBody OutboundOrder order) {
        return outboundOrderService.createOutboundOrder(order);
    }

    /**
     * 更新出库单（可同时更新明细）
     */
    @PutMapping
    public Result<OutboundOrder> updateOutboundOrder(@RequestBody OutboundOrder order) {
        return outboundOrderService.updateOutboundOrder(order);
    }

    /**
     * 更新出库单状态
     * 状态说明：1-暂存，2-待审核，3-待配货，4-配货中，5-已发货，6-已取消
     */
    @PutMapping("/{id}/status")
    public Result<OutboundOrder> updateOrderStatus(
            @PathVariable Integer id,
            @RequestParam Integer status,
            @RequestParam(required = false) String cancelReason) {
        return outboundOrderService.updateOrderStatus(id, status, cancelReason);
    }

    /**
     * 删除出库单（同时删除关联的明细）
     * 只有暂存状态的订单可以删除
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteOutboundOrder(@PathVariable Integer id) {
        return outboundOrderService.deleteOutboundOrder(id);
    }

    /**
     * 提交审核（状态：暂存 -> 待审核）
     */
    @GetMapping("/submit")
    public Map<String, Object> submitForApproval(@RequestParam Integer orderId) {
        return outboundOrderService.submitForApproval(orderId, "system", 1);
    }

    /**
     * 审核出库单
     */
    @GetMapping("/approve")
    public Map<String, Object> approveOrder(@RequestParam Integer orderId, @RequestParam Boolean approved) {

        return outboundOrderService.approveOrder(orderId, approved, "", "system", 1);
    }

    /**
     * 开始配货
     */
    @PostMapping("/start")
    public Map<String, Object> startOrder(@RequestBody OutboundBO outboundBO) {

        return outboundOrderService.startOrder(outboundBO, "system", 1);
    }


    /**
     * 确认商品出库（扣减库存，状态变为已发货）
     */
    @GetMapping("/confirm")
    public Map<String, Object> confirmShipment(@RequestParam Integer orderId) {

        return outboundOrderService.confirmShipment(orderId, "system", 1);
    }

    /**
     * 取消未发货的出库单（释放锁定库存）
     */
    @GetMapping("/cancel")
    public Map<String, Object> cancelOrder(@RequestParam Integer orderId) {

        return outboundOrderService.cancelOrder(orderId, "reason", "system", 1);
    }

}
