package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.OutboundOrder;
import com.shendu.wms.entity.OutboundOrderDetail;
import com.shendu.wms.mapper.OutboundOrderDetailMapper;
import com.shendu.wms.mapper.OutboundOrderMapper;
import com.shendu.wms.service.OutboundOrderDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单明细表Service实现类
 */
@Service
public class OutboundOrderDetailServiceImpl extends ServiceImpl<OutboundOrderDetailMapper, OutboundOrderDetail> implements OutboundOrderDetailService {

    @Autowired
    private OutboundOrderDetailMapper outboundOrderDetailMapper;

    @Autowired
    private OutboundOrderMapper outboundOrderMapper;

    @Override
    public Result<List<OutboundOrderDetail>> getDetailsByOrderId(Integer orderId) {
        try {
            // 验证订单是否存在
            OutboundOrder order = outboundOrderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);
            return Result.success(details);
        } catch (Exception e) {
            return Result.error("获取出库单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<OutboundOrderDetail> addDetail(OutboundOrderDetail detail) {
        try {
            // 验证订单是否存在
            Integer orderId = detail.getOutboundOrderId();
            if (orderId == null) {
                return Result.error("出库单ID不能为空");
            }

            OutboundOrder order = outboundOrderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 验证订单状态
            if (order.getStatus() != 1 && order.getStatus() != 2) {
                return Result.error("只有暂存(1)或待审核(2)状态的订单可以添加明细，当前订单状态：" + order.getStatus());
            }

            // 验证必填字段
            if (detail.getProductId() == null) {
                return Result.error("产品ID不能为空");
            }
            if (detail.getSku() == null || detail.getSku().trim().isEmpty()) {
                return Result.error("SKU不能为空");
            }
            if (detail.getRequiredCount() == null || detail.getRequiredCount() <= 0) {
                return Result.error("需求数量必须大于0");
            }

            // 初始化数量
            if (detail.getLockedCount() == null) {
                detail.setLockedCount(0);
            }
            if (detail.getProvidedCount() == null) {
                detail.setProvidedCount(0);
            }
            if (detail.getShortageCount() == null) {
                detail.setShortageCount(0);
            }

            // 设置时间和操作人
            LocalDateTime now = LocalDateTime.now();
            detail.setCreateAt(now);
            detail.setUpdateAt(now);
            detail.setCreateBy(order.getCreateBy());
            detail.setUpdateBy(order.getUpdateBy());

            outboundOrderDetailMapper.insert(detail);
            return Result.success(detail);
        } catch (Exception e) {
            throw new RuntimeException("添加出库单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> batchAddDetails(List<OutboundOrderDetail> details) {
        try {
            if (details == null || details.isEmpty()) {
                return Result.error("明细列表不能为空");
            }

            // 验证订单是否存在且状态合法
            Integer orderId = details.get(0).getOutboundOrderId();
            if (orderId == null) {
                return Result.error("出库单ID不能为空");
            }

            OutboundOrder order = outboundOrderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            if (order.getStatus() != 1 && order.getStatus() != 2) {
                return Result.error("只有暂存(1)或待审核(2)状态的订单可以添加明细，当前订单状态：" + order.getStatus());
            }

            LocalDateTime now = LocalDateTime.now();

            // 批量插入
            for (OutboundOrderDetail detail : details) {
                // 确保所有明细属于同一个订单
                if (!orderId.equals(detail.getOutboundOrderId())) {
                    return Result.error("所有明细必须属于同一个出库单");
                }

                // 验证必填字段
                if (detail.getProductId() == null) {
                    return Result.error("产品ID不能为空");
                }
                if (detail.getSku() == null || detail.getSku().trim().isEmpty()) {
                    return Result.error("SKU不能为空");
                }
                if (detail.getRequiredCount() == null || detail.getRequiredCount() <= 0) {
                    return Result.error("需求数量必须大于0");
                }

                // 初始化数量
                if (detail.getLockedCount() == null) {
                    detail.setLockedCount(0);
                }
                if (detail.getProvidedCount() == null) {
                    detail.setProvidedCount(0);
                }
                if (detail.getShortageCount() == null) {
                    detail.setShortageCount(0);
                }

                // 设置时间和操作人
                detail.setCreateAt(now);
                detail.setUpdateAt(now);
                detail.setCreateBy(order.getCreateBy());
                detail.setUpdateBy(order.getUpdateBy());
            }

            // 执行批量插入
            outboundOrderDetailMapper.batchInsert(details);
            return Result.success(true);
        } catch (Exception e) {
            throw new RuntimeException("批量添加出库单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<OutboundOrderDetail> updateDetail(OutboundOrderDetail detail) {
        try {
            if (detail.getId() == null) {
                return Result.error("明细ID不能为空");
            }

            OutboundOrderDetail existing = outboundOrderDetailMapper.selectById(detail.getId());
            if (existing == null) {
                return Result.error("出库单明细不存在");
            }

            // 验证订单状态
            OutboundOrder order = outboundOrderMapper.selectById(existing.getOutboundOrderId());
            if (order == null) {
                return Result.error("关联的出库单不存在");
            }

            if (order.getStatus() != 1 && order.getStatus() != 2) {
                return Result.error("只有暂存(1)或待审核(2)状态的订单可以修改明细，当前订单状态：" + order.getStatus());
            }

            // 保留创建信息，更新其他字段
            detail.setOutboundOrderId(existing.getOutboundOrderId());
            detail.setCreateAt(existing.getCreateAt());
            detail.setCreateBy(existing.getCreateBy());
            detail.setUpdateAt(LocalDateTime.now());
            detail.setUpdateBy(order.getUpdateBy());

            // 验证需求数量
            if (detail.getRequiredCount() != null && detail.getRequiredCount() <= 0) {
                return Result.error("需求数量必须大于0");
            }

            outboundOrderDetailMapper.updateById(detail);
            return Result.success(outboundOrderDetailMapper.selectById(detail.getId()));
        } catch (Exception e) {
            throw new RuntimeException("更新出库单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> deleteDetail(Integer id) {
        try {
            OutboundOrderDetail detail = outboundOrderDetailMapper.selectById(id);
            if (detail == null) {
                return Result.error("出库单明细不存在");
            }

            // 验证订单状态
            OutboundOrder order = outboundOrderMapper.selectById(detail.getOutboundOrderId());
            if (order == null) {
                return Result.error("关联的出库单不存在");
            }

            if (order.getStatus() != 1 && order.getStatus() != 2) {
                return Result.error("只有暂存(1)或待审核(2)状态的订单可以删除明细，当前订单状态：" + order.getStatus());
            }

            outboundOrderDetailMapper.deleteById(id);
            return Result.success(true);
        } catch (Exception e) {
            throw new RuntimeException("删除出库单明细失败: " + e.getMessage());
        }
    }

    @Override
    public Result<List<OutboundOrderDetail>> getDetailsByLogicRepoAndSku(Integer logicRepositoryId, String sku) {
        try {
            if (logicRepositoryId == null) {
                return Result.error("逻辑仓库ID不能为空");
            }
            if (sku == null || sku.trim().isEmpty()) {
                return Result.error("SKU不能为空");
            }

            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByLogicRepoAndSku(logicRepositoryId, sku);
            return Result.success(details);
        } catch (Exception e) {
            return Result.error("查询出库单明细失败: " + e.getMessage());
        }
    }
}
