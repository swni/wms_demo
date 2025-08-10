package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.OutboundOrderStatus;
import com.shendu.wms.common.Result;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.*;
import com.shendu.wms.mapper.*;
import com.shendu.wms.model.OutboundStorageResult;
import com.shendu.wms.model.bo.OutboundBO;
import com.shendu.wms.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 出库单Service实现类
 */
@Slf4j
@Service
public class OutboundOrderServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder> implements OutboundOrderService {

    @Autowired
    private OutboundOrderMapper outboundOrderMapper;

    @Autowired
    private OutboundOrderDetailMapper outboundOrderDetailMapper;

    @Autowired
    private RepositoryStorageMapper repositoryStorageMapper;

    @Autowired
    private LogicRepositoryStorageMapper logicRepositoryStorageMapper;

    @Autowired
    private LocationStorageMapper locationStorageMapper;

    @Autowired
    private PreOccupationResultMapper preOccupationResultMapper;

    @Autowired
    private PreAllocationResultMapper preAllocationResultMapper;

    @Autowired
    private LoggingService loggingService;
    @Autowired
    private RepositoryMapper repositoryMapper;

    @Override
    public Result<List<OutboundOrder>> getAllOutboundOrders() {
        try {
            List<OutboundOrder> orders = outboundOrderMapper.selectList(null);
            // 为每个订单加载明细
            loadOrderDetails(orders);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error("获取出库单列表失败: " + e.getMessage());
        }
    }

    @Override
    public Result<OutboundOrder> getOutboundOrderById(Integer id) {
        try {
            OutboundOrder order = outboundOrderMapper.selectById(id);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 加载订单明细
            loadOrderDetails(order);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("获取出库单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<OutboundOrder> getOutboundOrderByCode(String orderCode) {
        try {
            OutboundOrder order = outboundOrderMapper.selectByOrderCode(orderCode);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 加载订单明细
            loadOrderDetails(order);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("获取出库单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<List<OutboundOrder>> getOutboundOrdersByRepositoryAndStatus(Integer repositoryId, Integer status) {
        try {
            List<OutboundOrder> orders = outboundOrderMapper.selectByRepositoryAndStatus(repositoryId, status);
            // 为每个订单加载明细
            loadOrderDetails(orders);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error("获取出库单列表失败: " + e.getMessage());
        }
    }

    @Autowired
    private RepositoryStorageService repositoryStorageService;

    @Override
    @Transactional
    public Result<OutboundOrder> createOutboundOrder(OutboundOrder order) {
        // 生成出库单号
        String orderCode = "OUT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        order.setOutboundOrderCode(orderCode);

        // 默认状态为暂存
        if (order.getStatus() == null) {
            order.setStatus(1);
        }

        // 默认标记为正常
        if (order.getMark() == null) {
            order.setMark(1);
        }

        // 设置创建和更新时间
        LocalDateTime now = LocalDateTime.now();
        order.setCreateAt(now);
        order.setUpdateAt(now);

        // 保存出库单
        outboundOrderMapper.insert(order);
        Integer repositoryId = order.getRepositoryId();

        // 处理明细
        List<OutboundOrderDetail> details = order.getDetails();
        List<OutboundOrderDetail> newDetails = new ArrayList<>();
        if (details != null && !details.isEmpty()) {
            for (OutboundOrderDetail detail : details) {
                Integer requiredCount = detail.getRequiredCount();
                Integer logicRepositoryId = detail.getLogicRepositoryId();

                // 没有指定逻辑仓库，逻辑仓创建
                // 根据实体仓和sku查出所有逻辑仓
                List<LogicRepositoryStorage> logicRepositoryStorages = this.logicRepositoryStorageMapper.selectList(
                        new LambdaQueryWrapper<LogicRepositoryStorage>()
                                .eq(LogicRepositoryStorage::getRepositoryId, repositoryId)
                                .eq(LogicRepositoryStorage::getSku, detail.getSku())
                                .orderByAsc(LogicRepositoryStorage::getId)
                );

                Map<Integer, LogicRepositoryStorage> logicRepositoryStorageMap = logicRepositoryStorages.stream()
                        .collect(Collectors.toMap(LogicRepositoryStorage::getId, Function.identity()));
                LogicRepositoryStorage logicRepositoryStorage = null;

                //定义一个缺少的库存，如果大于0，证明不缺，小于0则等于缺少的数量
                Integer shortageCount = null;
                // 没有指定逻辑仓库
                if (logicRepositoryId == null
                        // 没有查到指定的仓库
                        || (logicRepositoryStorage = logicRepositoryStorageMap.get(logicRepositoryId)) == null
                        // 指定的仓库库存不足
                        || (shortageCount = (logicRepositoryStorage.getAvailableCount() - requiredCount)) < 0
                ) {
                    int newRequiredCount = shortageCount == null ? requiredCount : Math.abs(shortageCount);
                    for (int i = 0; i < logicRepositoryStorages.size() && newRequiredCount > 0; i++) {
                        LogicRepositoryStorage storage = logicRepositoryStorages.get(i);
                        // 排除自身
                        if (logicRepositoryStorage != null && logicRepositoryStorage.getId().equals(storage.getId())) continue;
                        Integer availableCount = storage.getAvailableCount();
                        // 逻辑仓可用库存数大于需求数量
                        if (availableCount >= newRequiredCount) {
                            OutboundOrderDetail outboundOrderDetail = new OutboundOrderDetail();
                            BeanUtils.copyProperties(detail, outboundOrderDetail);
                            // 设置明细关联的订单ID
                            outboundOrderDetail.setOutboundOrderId(order.getId());
                            // 初始化数量
                            outboundOrderDetail.setLogicRepositoryId(storage.getLogicRepositoryId());
                            outboundOrderDetail.setRequiredCount(newRequiredCount);
                            outboundOrderDetail.setLockedCount(0);
                            outboundOrderDetail.setProvidedCount(0);
                            outboundOrderDetail.setShortageCount(newRequiredCount);
                            // 设置明细的创建和更新时间
                            outboundOrderDetail.setCreateAt(now);
                            outboundOrderDetail.setUpdateAt(now);
                            outboundOrderDetail.setCreateBy(order.getCreateBy());
                            outboundOrderDetail.setUpdateBy(order.getUpdateBy());
                            newDetails.add(outboundOrderDetail);
                            break;
                        } else {
                            OutboundOrderDetail outboundOrderDetail = new OutboundOrderDetail();
                            BeanUtils.copyProperties(detail, outboundOrderDetail);
                            // 设置明细关联的订单ID
                            outboundOrderDetail.setOutboundOrderId(order.getId());
                            // 初始化数量
                            outboundOrderDetail.setLogicRepositoryId(storage.getLogicRepositoryId());
                            outboundOrderDetail.setRequiredCount(availableCount);
                            outboundOrderDetail.setLockedCount(0);
                            outboundOrderDetail.setProvidedCount(0);
                            outboundOrderDetail.setShortageCount(availableCount);
                            // 设置明细的创建和更新时间
                            outboundOrderDetail.setCreateAt(now);
                            outboundOrderDetail.setUpdateAt(now);
                            outboundOrderDetail.setCreateBy(order.getCreateBy());
                            outboundOrderDetail.setUpdateBy(order.getUpdateBy());
                            newDetails.add(outboundOrderDetail);
                            newRequiredCount -= availableCount;
                        }
                    }
                } else {

                    // 设置明细关联的订单ID
                    detail.setOutboundOrderId(order.getId());
                    // 初始化数量
                    detail.setLockedCount(0);
                    detail.setProvidedCount(0);
                    detail.setShortageCount(requiredCount);
                    // 设置明细的创建和更新时间
                    detail.setCreateAt(now);
                    detail.setUpdateAt(now);
                    detail.setCreateBy(order.getCreateBy());
                    detail.setUpdateBy(order.getUpdateBy());
                    newDetails.add(detail);
                }
            }

            // 批量插入明细
            outboundOrderDetailMapper.batchInsert(newDetails);
        }

        // 重新加载订单及明细
        return getOutboundOrderById(order.getId());
    }

    @Override
    @Transactional
    public Result<OutboundOrder> updateOutboundOrder(OutboundOrder order) {
        try {
            OutboundOrder existing = outboundOrderMapper.selectById(order.getId());
            if (existing == null) {
                return Result.error("出库单不存在");
            }

            // 已取消或已发货的订单不允许修改
            if (existing.getStatus() == 5 || existing.getStatus() == 6) {
                return Result.error("已发货或已取消的订单不允许修改");
            }

            // 不允许修改订单号
            order.setOutboundOrderCode(existing.getOutboundOrderCode());
            // 保留创建信息，只更新更新信息
            order.setCreateAt(existing.getCreateAt());
            order.setCreateBy(existing.getCreateBy());
            order.setUpdateAt(LocalDateTime.now());

            outboundOrderMapper.updateById(order);

            // 如果有明细，同步更新明细
            List<OutboundOrderDetail> details = order.getDetails();
            if (details != null && !details.isEmpty()) {
                for (OutboundOrderDetail detail : details) {
                    // 确保明细属于当前订单
                    detail.setOutboundOrderId(order.getId());
                    detail.setUpdateAt(LocalDateTime.now());
                    detail.setUpdateBy(order.getUpdateBy());

                    if (detail.getId() == null) {
                        // 新增明细
                        detail.setCreateAt(LocalDateTime.now());
                        detail.setCreateBy(order.getCreateBy());
                        outboundOrderDetailMapper.insert(detail);
                    } else {
                        // 更新已有明细，保留创建信息
                        OutboundOrderDetail oldDetail = outboundOrderDetailMapper.selectById(detail.getId());
                        if (oldDetail != null) {
                            detail.setCreateAt(oldDetail.getCreateAt());
                            detail.setCreateBy(oldDetail.getCreateBy());
                            outboundOrderDetailMapper.updateById(detail);
                        }
                    }
                }
            }

            // 重新加载完整订单信息
            return getOutboundOrderById(order.getId());
        } catch (Exception e) {
            throw new RuntimeException("更新出库单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<OutboundOrder> updateOrderStatus(Integer id, Integer status, String cancelReason) {
        try {
            OutboundOrder order = outboundOrderMapper.selectById(id);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 验证状态是否合法
            if (status < 1 || status > 6) {
                return Result.error("无效的状态值，状态值范围：1-6");
            }

            // 如果是取消订单，必须提供取消原因
            if (status == 6 && (cancelReason == null || cancelReason.trim().isEmpty())) {
                return Result.error("取消订单必须提供取消原因");
            }

            // 记录原状态用于业务逻辑判断
            Integer oldStatus = order.getStatus();

            // 更新状态
            order.setStatus(status);
            order.setCancelReason(cancelReason);
            order.setUpdateAt(LocalDateTime.now());
            outboundOrderMapper.updateById(order);

            // 状态变更业务逻辑处理
            handleStatusChange(order, oldStatus, status);

            // 加载订单明细
            loadOrderDetails(order);

            return Result.success(order);
        } catch (Exception e) {
            throw new RuntimeException("更新出库单状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> deleteOutboundOrder(Integer id) {
        try {
            OutboundOrder order = outboundOrderMapper.selectById(id);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 只有暂存状态的订单可以删除
            if (order.getStatus() != 1) {
                return Result.error("只有暂存状态的订单可以删除，当前订单状态：" + order.getStatus());
            }

            // 先删除明细
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(id);
            for (OutboundOrderDetail detail : details) {
                outboundOrderDetailMapper.deleteById(detail.getId());
            }

            // 再删除主单
            outboundOrderMapper.deleteById(id);
            return Result.success(true);
        } catch (Exception e) {
            throw new RuntimeException("删除出库单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<OutboundOrder> getOrderWithDetails(Integer id) {
        try {
            OutboundOrder order = outboundOrderMapper.selectById(id);
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 加载订单明细
            loadOrderDetails(order);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("获取出库单失败: " + e.getMessage());
        }
    }

    /**
     * 处理状态变更的业务逻辑
     */
    private void handleStatusChange(OutboundOrder order, Integer oldStatus, Integer newStatus) {
        // 这里可以添加状态变更时的业务逻辑
        // 例如：
        // 1. 订单取消时释放锁定的库存
        // 2. 订单发货时扣减实际库存
        // 3. 状态变更日志记录等

        if (newStatus == 6) { // 订单取消
            // 释放锁定的库存
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(order.getId());
            for (OutboundOrderDetail detail : details) {
                if (detail.getLockedCount() > 0) {
                    detail.setLockedCount(0);
                    detail.setUpdateAt(LocalDateTime.now());
                    outboundOrderDetailMapper.updateById(detail);
                }
            }
        } else if (oldStatus == 4 && newStatus == 5) { // 从配货中到已发货
            // 可以添加发货确认的业务逻辑
        }
    }

    /**
     * 为单个订单加载明细
     */
    private void loadOrderDetails(OutboundOrder order) {
        if (order != null) {
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(order.getId());
            order.setDetails(details);
        }
    }

    /**
     * 为多个订单加载明细
     */
    private void loadOrderDetails(List<OutboundOrder> orders) {
        if (orders != null && !orders.isEmpty()) {
            for (OutboundOrder order : orders) {
                loadOrderDetails(order);
            }
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOutboundOrder(OutboundOrder order, List<OutboundOrderDetail> details,
                                                   String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 生成出库单号
            String orderCode = "OUT" + System.currentTimeMillis();
            order.setOutboundOrderCode(orderCode);
            order.setStatus(1); // 1-暂存
            order.setMark(1); // 1-正常
            order.setCreateBy(operator);
            order.setUpdateBy(operator);
            order.setCreateAt(LocalDateTime.now());
            order.setUpdateAt(LocalDateTime.now());

            // 保存出库单
            baseMapper.insert(order);

            // 设置明细的订单ID和操作人信息
            for (OutboundOrderDetail detail : details) {
                detail.setOutboundOrderId(order.getId());
                detail.setLockedCount(0);
                detail.setProvidedCount(0);
                detail.setShortageCount(0);
                detail.setCreateBy(operator);
                detail.setUpdateBy(operator);
                detail.setCreateAt(LocalDateTime.now());
                detail.setUpdateAt(LocalDateTime.now());
            }

            // 批量保存明细
            outboundOrderDetailMapper.batchInsert(details);

            // TODO 记录流水日志

            result.put("success", true);
            result.put("message", "出库单创建成功（暂存状态）");
            result.put("orderId", order.getId());
            result.put("orderCode", orderCode);
        } catch (Exception e) {
            // TODO 记录错误日志

            result.put("success", false);
            result.put("message", "出库单创建失败：" + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitForApproval(Integer orderId, String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询出库单
            OutboundOrder order = baseMapper.selectById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "出库单不存在");
                return result;
            }

            // 检查当前状态是否为暂存
            if (order.getStatus() != 1) {
                result.put("success", false);
                result.put("message", "只有暂存状态的订单可以提交审核");
                return result;
            }

            // 检查是否有明细
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);
            if (details == null || details.isEmpty()) {
                result.put("success", false);
                result.put("message", "出库单没有明细，无法提交审核");
                return result;
            }

            // 更新状态为待审核
            order.setStatus(OutboundOrderStatus.待审核.getCode()); // 2-待审核
            order.setUpdateBy(operator);
            order.setUpdateAt(LocalDateTime.now());
            baseMapper.updateById(order);

            // TODO 记录流水日志

            result.put("success", true);
            result.put("message", "出库单已提交审核（待审核状态）");
            result.put("orderId", orderId);
        } catch (Exception e) {
            // 记录流水日志

            result.put("success", false);
            result.put("message", "提交审核失败：" + e.getMessage());
        }
        return result;
    }


    @Autowired
    private LogicRepositoryStorageService logicRepositoryStorageService;

    @Autowired
    private LocationStorageService locationStorageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> approveOrder(Integer orderId, boolean approved, String remark,
                                            String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        // 查询出库单
        Result<OutboundOrder> outboundOrderById = this.getOutboundOrderById(orderId);
        OutboundOrder order = outboundOrderById.getData();
        if (order == null) {
            result.put("success", false);
            result.put("message", "出库单不存在");
            return result;
        }

        // 检查当前状态是否为待审核
        if (order.getStatus() != OutboundOrderStatus.待审核.getCode()) {
            result.put("success", false);
            result.put("message", "只有待审核状态的订单可以进行审核操作");
            return result;
        }

        List<OutboundOrderDetail> details = order.getDetails();
        Integer repositoryId = order.getRepositoryId();
        Repository repository = repositoryMapper.selectById(repositoryId);
        if (repository == null) {
            result.put("success", false);
            result.put("message", "没有对应的仓库ID：" + repositoryId);
            return result;
        }

        Integer lockMode = repository.getLockMode();

        if (approved) {
            // 审核通过，状态变为待配货
            log.info("更改订单状态为待配货");
            order.setStatus(3); // 3-待配货
            // 预占
            if (lockMode == 1) {
                log.info("仓库为锁定模式为【预占】");
                preOccupationStorage(orderId, operator, details, result, order);

            } else {
                log.info("仓库为锁定模式为【预配】");
                preAllocateStorage(orderId, operator, details, result, order);
            }
        }

        order.setUpdateBy(operator);
        order.setUpdateAt(LocalDateTime.now());
        baseMapper.updateById(order);

        // 记录日志

        result.put("success", true);
        result.put("message", approved ? "审核通过，订单状态变为待配货" : "审核不通过，订单状态保持不变");
        result.put("orderId", orderId);
        return result;
    }

    @Autowired
    private LogicRepositoryService logicRepositoryService;

    private void preAllocateStorage(Integer orderId, String operator, List<OutboundOrderDetail> details, Map<String, Object> result, OutboundOrder order) {
        // 预配
        for (OutboundOrderDetail detail : details) {
            OutboundOrderDetail outboundOrderDetail = this.outboundOrderDetailMapper.selectById(detail.getId());
            int requiredCount = outboundOrderDetail.getRequiredCount() - outboundOrderDetail.getLockedCount();
            Integer logicRepositoryId = outboundOrderDetail.getLogicRepositoryId();
            LogicRepositoryStorage logicRepositoryStorage = this.logicRepositoryStorageMapper.selectByLogicRepoAndSku(logicRepositoryId, outboundOrderDetail.getSku());

            Integer availableCount = logicRepositoryStorage.getAvailableCount();
            log.info("订单详情号：{}, 需求数量：{}, 逻辑仓库库存数量：{}", outboundOrderDetail.getId(), requiredCount, availableCount);
            // 逻辑仓库存不足
            if (requiredCount > availableCount) {
                int shortedCount = requiredCount - availableCount;
                result.put("success", false);
                result.put("message", "商品缺货，SKU：" + outboundOrderDetail.getSku() + ", 缺货数量：" + shortedCount);
                order.setMark(2);
            }

            // 逻辑仓库存充足
            List<LocationStorage> locationStorages = this.locationStorageMapper.selectByLogicRepoAndSku(logicRepositoryId, outboundOrderDetail.getSku());
            List<LocationStorage> locationStorageList = locationStorages.stream().sorted(Comparator.comparing(LocationStorage::getPickingSerial)).toList();
            int index = 0;
            while (requiredCount > 0 && index < locationStorageList.size()) {
                // 按顺序拿到库位库存信息
                LocationStorage locationStorage = locationStorageList.get(index);
                index++;
                // 拿到可用库存
                Integer locationStorageAvailableCount = locationStorage.getAvailableCount();
                int allocatedCount = 0;

                OutboundOrderDetail newDetail = this.outboundOrderDetailMapper.selectById(detail.getId());

                // 库位库存不足
                if (requiredCount > locationStorageAvailableCount && locationStorageAvailableCount > 0) {
                    allocatedCount = locationStorageAvailableCount;
                    log.info("预配库位库存不足，订单详情号：{}, 需求数量：{}, 库位库存数量：{}", newDetail.getId(), requiredCount, allocatedCount);
                    this.locationStorageService.updateLockedCount(locationStorage, allocatedCount, orderId, order.getOutboundOrderCode(), 2, newDetail.getId());
                    LambdaUpdateWrapper<OutboundOrderDetail> wrapper = new LambdaUpdateWrapper<OutboundOrderDetail>()
                            .eq(OutboundOrderDetail::getId, newDetail.getId())
                            .set(OutboundOrderDetail::getShortageCount, newDetail.getShortageCount() - allocatedCount)
                            .set(OutboundOrderDetail::getLockedCount, newDetail.getLockedCount() + allocatedCount);
                    this.outboundOrderDetailMapper.update(wrapper);
                    requiredCount -= locationStorageAvailableCount;
                } else {
                    if (locationStorageAvailableCount == 0) continue;
                    allocatedCount = requiredCount;
                    log.info("预配库位库存充足，订单详情号：{}, 需求数量：{}, 库位库存数量：{}", outboundOrderDetail.getId(), requiredCount, locationStorageAvailableCount);
                    // 库位库存充足
                    this.locationStorageService.updateLockedCount(locationStorage, allocatedCount, orderId, order.getOutboundOrderCode(), 2, newDetail.getId());
                    LambdaUpdateWrapper<OutboundOrderDetail> wrapper = new LambdaUpdateWrapper<OutboundOrderDetail>()
                            .eq(OutboundOrderDetail::getId, newDetail.getId())
                            .set(OutboundOrderDetail::getShortageCount, newDetail.getShortageCount() - allocatedCount)
                            .set(OutboundOrderDetail::getLockedCount, newDetail.getLockedCount() + allocatedCount);
                    this.outboundOrderDetailMapper.update(wrapper);
                    requiredCount = 0;
                }


                // 记录预配结果
                PreAllocationResult build = PreAllocationResult.builder()
                        .orderId(orderId)
                        .orderDetailId(detail.getId())
                        .sku(detail.getSku())
                        .createAt(LocalDateTime.now())
                        .logicRepositoryId(logicRepositoryId)
                        .storageLocationId(locationStorage.getStorageLocationId())
                        .updateAt(LocalDateTime.now())
                        .preAllocatedCount(allocatedCount)
                        .repositoryId(locationStorage.getRepositoryId())
                        .status(1)
                        .createBy(operator)
                        .updateBy(operator)
                        .build();
                this.preAllocationResultMapper.insert(build);
            }
        }
    }

    private void preOccupationStorage(Integer orderId, String operator, List<OutboundOrderDetail> details, Map<String, Object> result, OutboundOrder order) {
        for (OutboundOrderDetail detail : details) {
            LogicRepositoryStorage logicRepositoryStorage = this.logicRepositoryStorageMapper.selectByLogicRepoAndSku(detail.getLogicRepositoryId(),
                    detail.getSku());
            Integer availableCount = logicRepositoryStorage.getAvailableCount();
            // 逻辑仓库存不足
            Integer requiredCount = detail.getRequiredCount() - detail.getLockedCount();
            log.info("订单详情号：{}, 需求数量：{}, 逻辑仓库库存数量：{}", detail.getId(), requiredCount, availableCount);
            if (requiredCount > availableCount) {
                result.put("success", false);
                order.setMark(2);
                int shortedCount = requiredCount - availableCount;
                result.put("message", "商品缺货，SKU：" + detail.getSku() + ", 缺货数量：" + shortedCount);
            }

            // 逻辑仓锁库存结果
            OutboundStorageResult outboundStorageResult = logicRepositoryStorageService.updateStorage(detail.getLogicRepositoryId(),
                    detail.getSku(), requiredCount, order.getId(), order.getOutboundOrderCode(),
                    2, detail.getId()
            );
            // 新锁定数量
            Integer lockedCount = outboundStorageResult.getLockedCount();
            LambdaUpdateWrapper<OutboundOrderDetail> wrapper = new LambdaUpdateWrapper<OutboundOrderDetail>()
                    .eq(OutboundOrderDetail::getId, detail.getId())
                    // 原锁定库存数量 + 新锁定数量
                    .set(OutboundOrderDetail::getLockedCount, lockedCount + detail.getLockedCount())
                    // 原待配货数量 - 新锁定数量
                    .set(OutboundOrderDetail::getShortageCount, detail.getShortageCount() - lockedCount);
            this.outboundOrderDetailMapper.update(wrapper);

            // 记录预占结果
            PreOccupationResult build = PreOccupationResult.builder()
                    .orderId(orderId)
                    .orderDetailId(detail.getId())
                    .sku(detail.getSku())
                    .createAt(LocalDateTime.now())
                    .logicRepositoryId(detail.getLogicRepositoryId())
                    .repositoryId(logicRepositoryStorage.getRepositoryId())
                    .updateAt(LocalDateTime.now())
                    // 此次预占库存数量
                    .preOccupiedCount(lockedCount)
                    .status(1)
                    .createBy(operator)
                    .updateBy(operator)
                    .build();
            this.preOccupationResultMapper.insert(build);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> preOccupyStock(Integer orderId, String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询出库单
            OutboundOrder order = baseMapper.selectById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "出库单不存在");
                return result;
            }

            // 检查订单状态
            if (order.getStatus() != 3) { // 3-待配货
                result.put("success", false);
                result.put("message", "只有待配货状态的订单可以执行预占操作");
                return result;
            }

            // 查询出库单明细
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);
            if (details == null || details.isEmpty()) {
                result.put("success", false);
                result.put("message", "出库单没有明细，无法执行预占操作");
                return result;
            }

            boolean hasShortage = false;
            StringBuilder shortageMsg = new StringBuilder();

            // 遍历明细执行预占
            for (OutboundOrderDetail detail : details) {
                Integer requiredCount = detail.getRequiredCount();
                Integer lockedCount = detail.getLockedCount();
                Integer needLockCount = requiredCount - lockedCount;

                if (needLockCount <= 0) {
                    continue; // 已经全部锁定，无需再处理
                }

                // 查询逻辑仓库库存
                QueryWrapper<LogicRepositoryStorage> logicQuery = new QueryWrapper<>();
                logicQuery.eq("logic_repository_id", detail.getLogicRepositoryId())
                        .eq("sku", detail.getSku());
                LogicRepositoryStorage logicStorage = logicRepositoryStorageMapper.selectOne(logicQuery);

                if (logicStorage == null) {
                    hasShortage = true;
                    shortageMsg.append("商品SKU：").append(detail.getSku()).append("在逻辑仓库中不存在库存记录；");
                    continue;
                }

                // 检查库存是否充足
                if (logicStorage.getProductCount() - logicStorage.getLockedCount() < needLockCount) {
                    hasShortage = true;
                    shortageMsg.append("商品SKU：").append(detail.getSku()).append("库存不足；");
                    continue;
                }

                // 更新逻辑仓库库存锁定数量
//                logicRepositoryStorageMapper.updateLockedCount(
//                        detail.getLogicRepositoryId(),
//                        detail.getSku(),
//                        needLockCount
//                );

                // 更新物理仓库库存锁定数量
//                repositoryStorageMapper.updateLockedCount(
//                        order.getRepositoryId(),
//                        detail.getSku(),
//                        needLockCount
//                );

                // 更新明细锁定数量
                detail.setLockedCount(requiredCount);
                detail.setUpdateBy(operator);
                detail.setUpdateAt(LocalDateTime.now());
                outboundOrderDetailMapper.updateById(detail);

                // 记录预占结果
                PreOccupationResult preResult = new PreOccupationResult();
                preResult.setOrderId(orderId);
                preResult.setOrderDetailId(detail.getId());
                preResult.setRepositoryId(order.getRepositoryId());
                preResult.setLogicRepositoryId(detail.getLogicRepositoryId());
                preResult.setSku(detail.getSku());
                preResult.setPreOccupiedCount(needLockCount);
                preResult.setStatus(1); // 1-有效
                preResult.setCreateBy(operator);
                preResult.setUpdateBy(operator);
                preResult.setCreateAt(LocalDateTime.now());
                preResult.setUpdateAt(LocalDateTime.now());
                preOccupationResultMapper.insert(preResult);

                // 记录库存操作日志
            }

            // 如果有缺货情况，更新订单标记
            if (hasShortage) {
                order.setMark(2); // 2-缺货
                result.put("success", false);
                result.put("message", "部分商品库存不足：" + shortageMsg.toString());

                // 记录缺货日志
                markAsShortage(orderId, shortageMsg.toString(), operator);
            } else {
                // 预占成功，更新订单状态为待配货
                result.put("success", true);
                result.put("message", "预占操作成功");
            }

            order.setUpdateBy(operator);
            order.setUpdateAt(LocalDateTime.now());
            baseMapper.updateById(order);

            // 记录系统日志

            result.put("orderId", orderId);
        } catch (Exception e) {
            // 记录错误日志

            result.put("success", false);
            result.put("message", "预占操作失败：" + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> preAllocateStock(Integer orderId, String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询出库单
            OutboundOrder order = baseMapper.selectById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "出库单不存在");
                return result;
            }

            // 检查订单状态
            if (order.getStatus() != 3) { // 3-待配货
                result.put("success", false);
                result.put("message", "只有待配货状态的订单可以执行预配操作");
                return result;
            }

            // 检查是否为缺货状态
            if (order.getMark() == 2) {
                result.put("success", false);
                result.put("message", "订单处于缺货状态，无法执行预配操作");
                return result;
            }

            // 查询出库单明细
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);
            if (details == null || details.isEmpty()) {
                result.put("success", false);
                result.put("message", "出库单没有明细，无法执行预配操作");
                return result;
            }

            // 遍历明细执行预配
            for (OutboundOrderDetail detail : details) {
                Integer requiredCount = detail.getRequiredCount();
                Integer providedCount = detail.getProvidedCount();
                Integer needAllocateCount = requiredCount - providedCount;

                if (needAllocateCount <= 0) {
                    continue; // 已经全部预配，无需再处理
                }

                // 查询该逻辑仓库下该商品的所有库位库存
                List<LocationStorage> locationStorages = locationStorageMapper.selectByLogicRepoAndSku(
                        detail.getLogicRepositoryId(),
                        detail.getSku()
                );

                if (locationStorages == null || locationStorages.isEmpty()) {
                    throw new RuntimeException("商品SKU：" + detail.getSku() + "在逻辑仓库中没有可用库位库存");
                }

                int allocatedCount = 0;

                // 遍历库位进行预配
                for (LocationStorage locationStorage : locationStorages) {
                    if (allocatedCount >= needAllocateCount) {
                        break;
                    }

                    // 计算可分配数量
                    int availableCount = locationStorage.getProductCount() - locationStorage.getLockedCount();
                    int allocateCount = Math.min(availableCount, needAllocateCount - allocatedCount);

                    if (allocateCount <= 0) {
                        continue;
                    }

                    // 更新库位库存锁定数量
//                    locationStorageMapper.updateLockedCount(
//                            locationStorage.getStorageLocationId(),
//                            detail.getSku(),
//                            allocateCount
//                    );

                    // 记录预配结果
                    PreAllocationResult preResult = new PreAllocationResult();
                    preResult.setOrderId(orderId);
                    preResult.setOrderDetailId(detail.getId());
                    preResult.setRepositoryId(order.getRepositoryId());
                    preResult.setLogicRepositoryId(detail.getLogicRepositoryId());
                    preResult.setStorageLocationId(locationStorage.getStorageLocationId());
                    preResult.setSku(detail.getSku());
                    preResult.setPreAllocatedCount(allocateCount);
                    preResult.setStatus(1); // 1-有效
                    preResult.setCreateBy(operator);
                    preResult.setUpdateBy(operator);
                    preResult.setCreateAt(LocalDateTime.now());
                    preResult.setUpdateAt(LocalDateTime.now());
                    preAllocationResultMapper.insert(preResult);

                    // 记录库存操作日志

                    allocatedCount += allocateCount;
                }

                // 检查是否完全预配
                if (allocatedCount < needAllocateCount) {
                    String msg = "商品SKU：" + detail.getSku() + "库位库存不足，无法完成预配";
                    markAsShortage(orderId, msg, operator);
                    throw new RuntimeException(msg);
                }

                // 更新明细已配数量
                detail.setProvidedCount(requiredCount);
                detail.setUpdateBy(operator);
                detail.setUpdateAt(LocalDateTime.now());
                outboundOrderDetailMapper.updateById(detail);
            }

            // 更新订单状态为配货中
            order.setStatus(4); // 4-配货中
            order.setUpdateBy(operator);
            order.setUpdateAt(LocalDateTime.now());
            baseMapper.updateById(order);

            // 记录系统日志
            SysOperationLog sysLog = new SysOperationLog();

            result.put("success", true);
            result.put("message", "预配操作成功");
            result.put("orderId", orderId);
        } catch (Exception e) {
            // 记录错误日志

            result.put("success", false);
            result.put("message", "预配操作失败：" + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> confirmShipment(Integer orderId, String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询出库单
            OutboundOrder order = baseMapper.selectById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "出库单不存在");
                return result;
            }

            // 检查订单状态
            if (order.getStatus() != 4) { // 4-配货中
                result.put("success", false);
                result.put("message", "只有配货中状态的订单可以确认出库");
                return result;
            }

            // 检查是否为缺货状态
            if (order.getMark() == 2) {
                result.put("success", false);
                result.put("message", "订单处于缺货状态，无法确认出库");
                return result;
            }

            // 查询出库单明细
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);
            if (details == null || details.isEmpty()) {
                result.put("success", false);
                result.put("message", "出库单没有明细，无法确认出库");
                return result;
            }

            // 遍历明细扣减库存
            for (OutboundOrderDetail detail : details) {
                Integer requiredCount = detail.getRequiredCount();

                // TODO 扣减库存时从库位->逻辑仓-》实体仓，预配到库位，预占不到库位

                // 1. 扣减物理仓库库存
//                repositoryStorageMapper.updateProductCount(
//                        order.getRepositoryId(),
//                        detail.getSku(),
//                        -requiredCount, // 扣减数量
//                        -detail.getLockedCount() // 释放锁定数量
//                );

                // 2. 扣减逻辑仓库库存
//                logicRepositoryStorageMapper.updateProductCount(
//                        detail.getLogicRepositoryId(),
//                        detail.getSku(),
//                        -requiredCount, // 扣减数量
//                        -detail.getLockedCount() // 释放锁定数量
//                );

                // 3. 查询该明细的预配记录，扣减库位库存
                QueryWrapper<PreAllocationResult> preAllocQuery = new QueryWrapper<>();
                preAllocQuery.eq("order_detail_id", detail.getId())
                        .eq("status", 1);
                List<PreAllocationResult> preAllocResults = preAllocationResultMapper.selectList(preAllocQuery);

                for (PreAllocationResult preAlloc : preAllocResults) {
                    // 扣减库位库存
//                    locationStorageMapper.updateProductCount(
//                            preAlloc.getStorageLocationId(),
//                            detail.getSku(),
//                            -preAlloc.getPreAllocatedCount(), // 扣减数量
//                            -preAlloc.getPreAllocatedCount()  // 释放锁定数量
//                    );

                    // 标记预配记录为已取消
                    preAlloc.setStatus(2); // 2-已取消
                    preAlloc.setCancelTime(LocalDateTime.now());
                    preAlloc.setUpdateBy(operator);
                    preAlloc.setUpdateAt(LocalDateTime.now());
                    preAllocationResultMapper.updateById(preAlloc);
                }

                // 4. 查询该明细的预占记录，标记为已取消
                QueryWrapper<PreOccupationResult> preOccupyQuery = new QueryWrapper<>();
                preOccupyQuery.eq("order_detail_id", detail.getId())
                        .eq("status", 1);
                List<PreOccupationResult> preOccupyResults = preOccupationResultMapper.selectList(preOccupyQuery);

                for (PreOccupationResult preOccupy : preOccupyResults) {
                    preOccupy.setStatus(2); // 2-已取消
                    preOccupy.setCancelTime(LocalDateTime.now());
                    preOccupy.setUpdateBy(operator);
                    preOccupy.setUpdateAt(LocalDateTime.now());
                    preOccupationResultMapper.updateById(preOccupy);
                }

                // 记录库存操作日志（出库）
            }

            // 更新订单状态为已发货
            order.setStatus(5); // 5-已发货
            order.setUpdateBy(operator);
            order.setUpdateAt(LocalDateTime.now());
            baseMapper.updateById(order);

            // 记录系统日志

            result.put("success", true);
            result.put("message", "确认出库成功，订单状态变为已发货");
            result.put("orderId", orderId);
        } catch (Exception e) {
            // 记录错误日志

            result.put("success", false);
            result.put("message", "确认出库失败：" + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cancelOrder(Integer orderId, String reason, String operator,
                                           Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询出库单
            Result<OutboundOrder> outboundOrderById = this.getOutboundOrderById(orderId);
            OutboundOrder order = outboundOrderById.getData();
            if (order == null) {
                result.put("success", false);
                result.put("message", "出库单不存在");
                return result;
            }

            // 检查订单状态（已发货的订单不能取消）
            if (order.getStatus() == 5) { // 5-已发货
                result.put("success", false);
                result.put("message", "已发货的订单不能取消");
                return result;
            }

            // 已取消的订单无需再次取消
            if (order.getStatus() == 6) { // 6-已取消
                result.put("success", false);
                result.put("message", "订单已取消");
                return result;
            }

            // 查询出库单明细
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);

            Integer repositoryId = order.getRepositoryId();
            Repository repository = this.repositoryMapper.selectById(repositoryId);
            Integer lockMode = repository.getLockMode();

            // 释放预配的库存
            if (details != null && !details.isEmpty()) {

                for (OutboundOrderDetail detail : details) {
                    if (lockMode == 2) {
                        // 1. 释放预配记录并恢复库位库存锁定
                        QueryWrapper<PreAllocationResult> preAllocQuery = new QueryWrapper<>();
                        preAllocQuery.eq("order_detail_id", detail.getId())
                                .eq("status", 1);
                        List<PreAllocationResult> preAllocResults = preAllocationResultMapper.selectList(preAllocQuery);
                        if (preAllocResults == null || preAllocResults.isEmpty()) continue;

                        for (PreAllocationResult preAlloc : preAllocResults) {
                            releasePreAllocationStorage(orderId, operator, detail, preAlloc, order);
                        }
                    } else {
                        // 2. 释放预占记录并恢复逻辑仓库和物理仓库库存锁定
                        QueryWrapper<PreOccupationResult> preOccupyQuery = new QueryWrapper<>();
                        preOccupyQuery.eq("order_detail_id", detail.getId())
                                .eq("status", 1);
                        List<PreOccupationResult> preOccupyResults = preOccupationResultMapper.selectList(preOccupyQuery);
                        if (preOccupyResults == null || preOccupyResults.isEmpty()) continue;

                        for (PreOccupationResult preOccupy : preOccupyResults) {
                            releasePreOccupationStorage(operator, detail, preOccupy, order);
                        }
                    }

                }
            }

            // 更新订单状态为已取消
            order.setStatus(6); // 6-已取消
            order.setCancelReason(reason);
            order.setUpdateBy(operator);
            order.setUpdateAt(LocalDateTime.now());
            baseMapper.updateById(order);

            // 记录系统日志

            result.put("success", true);
            result.put("message", "订单已取消，库存已释放");
            result.put("orderId", orderId);
        } catch (Exception e) {
            // 记录错误日志

            result.put("success", false);
            result.put("message", "取消订单失败：" + e.getMessage());
        }
        return result;
    }

    private void releasePreOccupationStorage(String operator, OutboundOrderDetail detail, PreOccupationResult preOccupy, OutboundOrder order) {
        // 释放预占库存
        this.logicRepositoryStorageService.updateUnlockCount(
                preOccupy.getLogicRepositoryId(),
                preOccupy.getSku(),
                preOccupy.getPreOccupiedCount(),
                preOccupy.getOrderId(),
                order.getOutboundOrderCode(),
                6,
                detail.getId()
        );
        // 标记预占记录为已取消
        preOccupy.setStatus(2); // 2-已取消
        preOccupy.setCancelTime(LocalDateTime.now());
        preOccupy.setUpdateBy(operator);
        preOccupy.setUpdateAt(LocalDateTime.now());
        preOccupationResultMapper.updateById(preOccupy);
    }

    private void releasePreAllocationStorage(Integer orderId, String operator, OutboundOrderDetail detail, PreAllocationResult preAlloc, OutboundOrder order) {
        // 恢复库位库存锁定数量
        locationStorageService.updateUnlockCount(
                preAlloc.getStorageLocationId(),
                detail.getSku(),
                preAlloc.getPreAllocatedCount(), // 负数表示释放锁定
                orderId,
                order.getOutboundOrderCode(),
                6,
                detail.getId()
        );

        // 标记预配记录为已取消
        preAlloc.setStatus(2); // 2-已取消
        preAlloc.setCancelTime(LocalDateTime.now());
        preAlloc.setUpdateBy(operator);
        preAlloc.setUpdateAt(LocalDateTime.now());
        preAllocationResultMapper.updateById(preAlloc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> markAsShortage(Integer orderId, String reason, String operator) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询出库单
            OutboundOrder order = baseMapper.selectById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "出库单不存在");
                return result;
            }

            // 更新订单标记为缺货
            order.setMark(2); // 2-缺货
            order.setUpdateBy(operator);
            order.setUpdateAt(LocalDateTime.now());
            baseMapper.updateById(order);

            // 更新明细缺货数量
            List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(orderId);
            if (details != null && !details.isEmpty()) {
                for (OutboundOrderDetail detail : details) {
                    int shortageCount = detail.getRequiredCount() - detail.getLockedCount();
                    if (shortageCount > 0) {
                        detail.setShortageCount(shortageCount);
                        detail.setUpdateBy(operator);
                        detail.setUpdateAt(LocalDateTime.now());
                        outboundOrderDetailMapper.updateById(detail);
                    }
                }
            }

            result.put("success", true);
            result.put("message", "订单已标记为缺货状态");
            result.put("orderId", orderId);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "标记缺货状态失败：" + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processShortageOrders() {
        // 查询所有缺货状态且未取消、未发货的订单
        QueryWrapper<OutboundOrder> query = new QueryWrapper<>();
        query.eq("mark", 2) // 2-缺货
                .eq("status", 3); // 排除已发货和已取消

        List<OutboundOrder> shortageOrders = baseMapper.selectList(query);
        if (shortageOrders == null || shortageOrders.isEmpty()) {
            return;
        }

        // 处理每个缺货订单
        for (OutboundOrder order : shortageOrders) {
            try {
                // 查询订单明细
                List<OutboundOrderDetail> details = outboundOrderDetailMapper.selectByOrderId(order.getId());
                if (details == null || details.isEmpty()) {
                    continue;
                }

                // 检查所有商品是否库存已满足
                boolean allItemsAvailable = true;

                for (OutboundOrderDetail detail : details) {
                    // 计算还需要的数量
                    int neededCount = detail.getRequiredCount() - detail.getLockedCount();
                    if (neededCount <= 0) {
                        continue;
                    }

                    // 检查逻辑仓库库存是否满足
                    QueryWrapper<LogicRepositoryStorage> logicQuery = new QueryWrapper<>();
                    logicQuery.eq("logic_repository_id", detail.getLogicRepositoryId())
                            .eq("sku", detail.getSku());
                    LogicRepositoryStorage logicStorage = logicRepositoryStorageMapper.selectOne(logicQuery);

                    if (logicStorage == null ||
                            (logicStorage.getProductCount() - logicStorage.getLockedCount() < neededCount)) {
                        allItemsAvailable = false;
                        break;
                    }
                }

                // 如果所有商品库存都已满足，继续出库流程
                if (allItemsAvailable) {
                    // 重置订单标记为正常
                    order.setMark(1); // 1-正常
                    order.setUpdateBy("system");
                    order.setUpdateAt(LocalDateTime.now());
                    baseMapper.updateById(order);

                    // 如果订单处于待配货状态，自动执行预占
                    if (order.getStatus() == 3) {
                        preOccupyStock(order.getId(), "system", 0);
                    }

                    // 记录系统日志
                }
            } catch (Exception e) {
                // 记录错误日志
            }
        }
    }

    @Override
    public Map<String, Object> startOrder(OutboundBO outboundBO, String operator, Integer operatorId) {
        Map<String, Object> result = new HashMap<>();
        // 查询出库单
        Integer orderId = outboundBO.getOrderId();
        Result<OutboundOrder> outboundOrderById = this.getOutboundOrderById(orderId);
        OutboundOrder order = outboundOrderById.getData();
        if (order == null) {
            result.put("success", false);
            result.put("message", "出库单不存在");
            return result;
        }

        // 检查当前状态是否为待审核
        Integer status = order.getStatus();
        if ((status != 3 && status != 4) && order.getMark() == 1) {
            result.put("success", false);
            result.put("message", "只有待配货，配货中状态，且不缺货的订单可以进行配货操作");
            return result;
        }

        Integer repositoryId = order.getRepositoryId();
        Repository repository = repositoryMapper.selectById(repositoryId);
        if (repository == null) {
            result.put("success", false);
            result.put("message", "没有对应的仓库ID：" + repositoryId);
            return result;
        }

        // 扣库存
        this.locationStorageService.removeStorage(
                outboundBO.getStorageLocationId(),
                outboundBO.getSku(),
                outboundBO.getCount(),
                outboundBO.getOrderId(),
                outboundBO.getOrderCode(),
                outboundBO.getOrderType(),
                outboundBO.getOrderDetailId()
        );

        Map<Integer, OutboundOrderDetail> orderDetailMap = order.getDetails().stream().collect(Collectors.toMap(OutboundOrderDetail::getId, Function.identity()));
        Integer orderDetailId = outboundBO.getOrderDetailId();
        OutboundOrderDetail outboundOrderDetail = orderDetailMap.get(orderDetailId);
        int providedCount = outboundOrderDetail.getProvidedCount() + outboundBO.getCount();
        Integer requiredCount = outboundOrderDetail.getRequiredCount();
        outboundOrderDetail.setProvidedCount(providedCount);
        this.outboundOrderDetailMapper.update(
                new LambdaUpdateWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getId, orderDetailId)
                        .set(OutboundOrderDetail::getProvidedCount, providedCount)
        );

        int newStatus = requiredCount == providedCount ? checkOrderStatus(order.getDetails()) : OutboundOrderStatus.配货中.getCode();
        this.outboundOrderMapper.update(new LambdaUpdateWrapper<OutboundOrder>()
                .eq(OutboundOrder::getId, orderId)
                .set(OutboundOrder::getUpdateBy, operator)
                .set(OutboundOrder::getUpdateAt, LocalDateTime.now())
                .set(OutboundOrder::getStatus, newStatus)
        );

        result.put("success", true);
        result.put("message", "开始配货，订单状态为: " + newStatus);
        return result;
    }

    private Integer checkOrderStatus(List<OutboundOrderDetail> details) {
        int status = 5;
        for (OutboundOrderDetail detail : details) {
            if (detail.getProvidedCount() < detail.getRequiredCount()) status = 4;
        }
        return status;
    }
}

