package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.*;
import com.shendu.wms.mapper.*;
import com.shendu.wms.service.OutboundOrderService;
import com.shendu.wms.service.PickingGuideService;
import com.shendu.wms.service.RepositoryService;
import com.shendu.wms.service.StorageLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 配货指引Service实现类
 */
@Service
public class PickingGuideServiceImpl implements PickingGuideService {

    @Autowired
    private PickingGuideMapper pickingGuideMapper;
    @Autowired
    private OutboundOrderMapper outboundOrderMapper;
    @Autowired
    private OutboundOrderService outboundOrderService;
    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private PreAllocationResultMapper preAllocationResultMapper;
    @Autowired
    private PreOccupationResultMapper preOccupationResultMapper;
    @Autowired
    private LocationStorageMapper locationStorageMapper;
    @Autowired
    private StorageLocationService storageLocationService;


    @Override
    public Result<List<PickingLocationGuide>> getPickingLocations(
            Integer outboundOrderId, boolean includeAllocated, boolean includeOccupied) {
        try {
            // 验证参数
            if (outboundOrderId == null) {
                return Result.error("出库单ID不能为空");
            }

            // 验证出库单是否存在
            Result<OutboundOrder> orderWithDetails = this.outboundOrderService.getOrderWithDetails(outboundOrderId);
            OutboundOrder order = orderWithDetails.getData();
            if (order == null) {
                return Result.error("出库单不存在");
            }

            // 验证出库单状态是否允许配货
            if (order.getStatus() != 3 && order.getStatus() != 4) {
                return Result.error("只有已审核(3)或部分配货(4)状态的订单可以进行配货");
            }

            Repository repository = repositoryService.getById(order.getRepositoryId());
            Integer lockMode = repository.getLockMode();
            if (lockMode == 1) {
                // 预占指引
            } else {
                // 预配指引

            }
            List<OutboundOrderDetail> details = order.getDetails();


            // 查询配货库位指引
            List<PickingLocationGuide> guides = pickingGuideMapper.selectPickingLocations(
                    outboundOrderId, includeAllocated, includeOccupied);

            return Result.success(guides);
        } catch (Exception e) {
            return Result.error("查询配货库位指引失败: " + e.getMessage());
        }
    }

    @Override
    public Result<PickingLocationGuide> getBySequence(Integer outboundOrderId, Integer sequence) {
        try {
            // 验证参数
            if (outboundOrderId == null || sequence == null || sequence <= 0) {
                return Result.error("出库单ID和拣货序号不能为空，且序号必须大于0");
            }

            // 验证出库单是否存在
            if (outboundOrderMapper.selectById(outboundOrderId) == null) {
                return Result.error("出库单不存在");
            }

            // 查询指定序号的库位指引
            PickingLocationGuide guide = pickingGuideMapper.selectBySequence(outboundOrderId, sequence);
            if (guide == null) {
                return Result.error("指定序号的库位指引不存在");
            }

            return Result.success(guide);
        } catch (Exception e) {
            return Result.error("查询指定序号的库位指引失败: " + e.getMessage());
        }
    }

    @Override
    public Result<PickingLocationGuide> getNextSequence(Integer outboundOrderId) {
        try {

            // 验证出库单是否存在
            Result<OutboundOrder> orderWithDetails = this.outboundOrderService.getOrderWithDetails(outboundOrderId);
            OutboundOrder order = orderWithDetails.getData();
            if (order == null) {
                return Result.error("出库单不存在");
            }

            Repository repository = repositoryService.getById(order.getRepositoryId());
            Integer lockMode = repository.getLockMode();
            Integer pickingOrder = repository.getPickingOrder();
            List<OutboundOrderDetail> details = order.getDetails();

            for (OutboundOrderDetail detail : details) {
                if (lockMode == 1) {
                    // 预占指引
                    List<LocationStorage> locationStorages = this.locationStorageMapper.selectList(
                            new LambdaQueryWrapper<LocationStorage>()
                                    .eq(LocationStorage::getRepositoryId, order.getRepositoryId())
                                    .eq(LocationStorage::getLogicRepositoryId, detail.getLogicRepositoryId())
//                                    .eq(LocationStorage::getSku, detail.getSku())
                                    .orderBy(pickingOrder != null, pickingOrder == 1, LocationStorage::getPickingSerial)
                    );

                    for (LocationStorage locationStorage : locationStorages) {
                        int availableCount = locationStorage.getProductCount() - locationStorage.getLockedCount();
                        if (availableCount > 0) {
                            StorageLocation storageLocation = this.storageLocationService.getById(locationStorage.getStorageLocationId());
                            return Result.success(
                                    PickingLocationGuide.builder()
                                            .locationId(locationStorage.getStorageLocationId())
                                            .sku(locationStorage.getSku())
                                            .locationCode(storageLocation.getStorageLocationCode())
                                            .locationName(storageLocation.getStorageLocationName())
                                            .pickedCount(detail.getShortageCount() > availableCount ? availableCount : detail.getShortageCount())
                                            .build()
                            );
                        }
                    }

                } else {
                    // 预配指引
                    List<PreAllocationResult> preAllocationResults = this.preAllocationResultMapper.selectList(
                            new LambdaQueryWrapper<PreAllocationResult>()
                                    .eq(PreAllocationResult::getRepositoryId, order.getRepositoryId())
                                    .eq(PreAllocationResult::getLogicRepositoryId, detail.getLogicRepositoryId())
                                    .eq(PreAllocationResult::getSku, detail.getSku())
                                    .eq(PreAllocationResult::getOrderId, order.getId())
                                    .eq(PreAllocationResult::getOrderDetailId, detail.getId())
                                    .eq(PreAllocationResult::getStatus, 1)
                                    .gt(PreAllocationResult::getPreAllocatedCount, 0)
                                    .orderBy(pickingOrder != null, pickingOrder == 1, PreAllocationResult::getOrderDetailId)
                    );
                    PreAllocationResult preAllocationResult = preAllocationResults.get(0);
                    StorageLocation storageLocation = this.storageLocationService.getById(preAllocationResult.getStorageLocationId());
                    return Result.success(
                            PickingLocationGuide.builder()
                                    .locationId(preAllocationResult.getStorageLocationId())
                                    .sku(preAllocationResult.getSku())
                                    .locationCode(storageLocation.getStorageLocationCode())
                                    .locationName(storageLocation.getStorageLocationName())
                                    .pickedCount(preAllocationResult.getPreAllocatedCount())
                                    .build()
                    );
                }
            }

            return Result.success(null);
        } catch (Exception e) {
            return Result.error("查询下一个库位指引失败: " + e.getMessage());
        }
    }

    @Override
    public Result<PickingLocationGuide> getPrevSequence(Integer outboundOrderId, Integer currentSequence) {
        try {
            // 验证参数
            if (outboundOrderId == null || currentSequence == null || currentSequence <= 1) {
                return Result.error("参数不合法或当前已是第一个序号");
            }

            // 查询上一个序号的库位指引
            Integer prevSequence = currentSequence - 1;
            PickingLocationGuide guide = pickingGuideMapper.selectBySequence(outboundOrderId, prevSequence);
            if (guide == null) {
                return Result.error("上一个序号的库位指引不存在");
            }

            return Result.success(guide);
        } catch (Exception e) {
            return Result.error("查询上一个库位指引失败: " + e.getMessage());
        }
    }
}
