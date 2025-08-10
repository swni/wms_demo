package com.shendu.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.OutboundOrder;
import com.shendu.wms.entity.OutboundOrderDetail;
import com.shendu.wms.model.bo.OutboundBO;

import java.util.List;
import java.util.Map;

/**
 * 出库单Service接口
 */
public interface OutboundOrderService extends IService<OutboundOrder> {

    /**
     * 获取所有出库单（包含明细）
     */
    Result<List<OutboundOrder>> getAllOutboundOrders();

    /**
     * 根据ID获取出库单（包含明细）
     */
    Result<OutboundOrder> getOutboundOrderById(Integer id);

    /**
     * 根据订单号获取出库单（包含明细）
     */
    Result<OutboundOrder> getOutboundOrderByCode(String orderCode);

    /**
     * 根据仓库ID和状态获取出库单列表
     */
    Result<List<OutboundOrder>> getOutboundOrdersByRepositoryAndStatus(Integer repositoryId, Integer status);

    /**
     * 创建出库单（可包含明细）
     */
    Result<OutboundOrder> createOutboundOrder(OutboundOrder order);

    /**
     * 更新出库单（可同时更新明细）
     */
    Result<OutboundOrder> updateOutboundOrder(OutboundOrder order);

    /**
     * 更新出库单状态
     */
    Result<OutboundOrder> updateOrderStatus(Integer id, Integer status, String cancelReason);

    /**
     * 删除出库单（同时删除关联的明细）
     */
    Result<Boolean> deleteOutboundOrder(Integer id);

    /**
     * 获取出库单及其明细
     */
    Result<OutboundOrder> getOrderWithDetails(Integer id);

    /**
     * 创建出库单（状态：暂存）
     */
    Map<String, Object> createOutboundOrder(OutboundOrder order, List<OutboundOrderDetail> details,
                                            String operator, Integer operatorId);

    /**
     * 提交审核（状态：暂存 -> 待审核）
     */
    Map<String, Object> submitForApproval(Integer orderId, String operator, Integer operatorId);

    /**
     * 审核出库单
     *
     * @param approved 是否通过
     * @return 处理结果
     */
    Map<String, Object> approveOrder(Integer orderId, boolean approved, String remark,
                                     String operator, Integer operatorId);

    /**
     * 库存预占（锁定逻辑仓库库存）
     */
    Map<String, Object> preOccupyStock(Integer orderId, String operator, Integer operatorId);

    /**
     * 库存预配（锁定库位库存）
     */
    Map<String, Object> preAllocateStock(Integer orderId, String operator, Integer operatorId);

    /**
     * 确认商品出库（扣减库存，状态变为已发货）
     */
    Map<String, Object> confirmShipment(Integer orderId, String operator, Integer operatorId);

    /**
     * 取消未发货的出库单（释放锁定库存）
     */
    Map<String, Object> cancelOrder(Integer orderId, String reason, String operator,
                                    Integer operatorId);

    /**
     * 设置出库单为缺货状态
     */
    Map<String, Object> markAsShortage(Integer orderId, String reason, String operator);

    /**
     * 处理缺货订单（当库存满足时）
     */
    void processShortageOrders();

    Map<String, Object> startOrder(OutboundBO outboundBO, String operator, Integer operatorId);
}
