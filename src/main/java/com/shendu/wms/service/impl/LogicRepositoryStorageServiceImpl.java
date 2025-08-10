package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.*;
import com.shendu.wms.mapper.LogicRepositoryStorageMapper;
import com.shendu.wms.mapper.PreAllocationResultMapper;
import com.shendu.wms.mapper.PreOccupationResultMapper;
import com.shendu.wms.model.OutboundStorageResult;
import com.shendu.wms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LogicRepositoryStorageServiceImpl extends ServiceImpl<LogicRepositoryStorageMapper, LogicRepositoryStorage>
        implements LogicRepositoryStorageService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RepositoryStorageService repositoryStorageService;

    @Autowired
    private LogicRepositoryService logicRepositoryService;

    @Autowired
    private StorageLocationService storageLocationService;

    @Autowired
    private LocationStorageService locationStorageService;
    @Autowired
    private LoggingService loggingService;

    @Override
    public IPage<LogicRepositoryStorage> selectPage(Page<LogicRepositoryStorage> page, LogicRepositoryStorage queryEntity) {
        LambdaQueryWrapper<LogicRepositoryStorage> wrapper = new LambdaQueryWrapper<>();

        if (queryEntity != null) {
            if (queryEntity.getRepositoryId() != null) {
                wrapper.eq(LogicRepositoryStorage::getRepositoryId, queryEntity.getRepositoryId());
            }
            if (queryEntity.getLogicRepositoryId() != null) {
                wrapper.eq(LogicRepositoryStorage::getLogicRepositoryId, queryEntity.getLogicRepositoryId());
            }
            if (queryEntity.getSku() != null) {
                wrapper.like(LogicRepositoryStorage::getSku, queryEntity.getSku());
            }
        }

        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<LogicRepositoryStorage> getByLogicRepositoryId(Integer logicRepositoryId) {
        return baseMapper.selectByLogicRepositoryId(logicRepositoryId);
    }

    @Override
    public LogicRepositoryStorage getByLogicRepoAndSku(Integer logicRepositoryId, String sku) {
        return baseMapper.selectByLogicRepoAndSku(logicRepositoryId, sku);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveLogicRepositoryStorage(LogicRepositoryStorage storage) {
        // 1. 验证物理仓库存在性
        Repository repository = repositoryService.getById(storage.getRepositoryId());
        if (repository == null || repository.getDeleted() == 1) {
            throw new RuntimeException("物理仓库不存在或已被删除");
        }

        // 2. 验证逻辑仓库存在性
        LogicRepository logicRepo = logicRepositoryService.getById(storage.getLogicRepositoryId());
        if (logicRepo == null || logicRepo.getDeleted() == 1) {
            throw new RuntimeException("逻辑仓库不存在或已被删除");
        }

        // 3. 验证逻辑仓库属于指定物理仓库
        if (!logicRepo.getRepositoryId().equals(storage.getRepositoryId())) {
            throw new RuntimeException("逻辑仓库不属于指定的物理仓库");
        }

        // 4. 验证SKU格式
        if (!storage.getSku().contains("#")) {
            throw new RuntimeException("SKU格式不正确，必须包含#分隔符");
        }

        // 5. 验证库存记录是否已存在
        LogicRepositoryStorage existing = getByLogicRepoAndSku(
                storage.getLogicRepositoryId(),
                storage.getSku()
        );
        if (existing != null) {
            throw new RuntimeException("该逻辑仓库中已存在此商品的库存记录: " + storage.getSku());
        }

        // 6. 验证库存数量约束
        if (storage.getLockedCount() > storage.getProductCount()) {
            throw new RuntimeException("锁定数量不能大于总库存数量");
        }

        return save(storage);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateStock(Integer logicRepositoryId, String sku, int productCountChange, int lockedCountChange) {
        // 1. 查询库存记录
        LogicRepositoryStorage storage = getByLogicRepoAndSku(logicRepositoryId, sku);
        if (storage == null) {
            // 如果是新增库存且变动为正数，则创建新记录
            if (productCountChange > 0 && lockedCountChange == 0) {
                LogicRepository logicRepo = logicRepositoryService.getById(logicRepositoryId);
                if (logicRepo == null) {
                    throw new RuntimeException("逻辑仓库不存在");
                }

                storage = new LogicRepositoryStorage();
                storage.setRepositoryId(logicRepo.getRepositoryId());
                storage.setLogicRepositoryId(logicRepositoryId);
                storage.setSku(sku);
                storage.setProductCount(productCountChange);
                storage.setLockedCount(0);
                return save(storage);
            } else {
                throw new RuntimeException("库存记录不存在，无法进行库存变动");
            }
        }

        // 2. 执行库存更新
        int rows = baseMapper.updateStock(storage.getId(), productCountChange, lockedCountChange);
        if (rows == 0) {
            throw new RuntimeException("库存更新失败，可能是库存不足或参数错误");
        }

        return true;
    }

    //无论预占，预配，逻辑仓货物不够，直接返回缺货
    //货够，预占直接锁定逻辑仓，实体仓库存，不处理库位库存
    //预配，按顺序锁定库位库存，然后锁定逻辑仓，实体仓库存
    @Override
    public OutboundStorageResult updateStorage(Integer logicRepositoryId, String sku, int productCountChange, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        LogicRepositoryStorage storage = getByLogicRepoAndSku(logicRepositoryId, sku);
        Repository repository = repositoryService.getById(storage.getRepositoryId());
        Integer lockMode = repository.getLockMode();

        // 可用库存数
        Integer availableCount = storage.getAvailableCount();
        int actualLocked = 0;
        OutboundStorageResult result;
        if (availableCount > productCountChange) {
            actualLocked = productCountChange;
            result = OutboundStorageResult.builder()
                    .success(true)
                    .lockedCount(productCountChange)
                    .requiredCount(productCountChange)
                    .build();
        } else {
            // 库存不足
            actualLocked = availableCount;
            result = OutboundStorageResult.builder()
                    .success(false)
                    .requiredCount(productCountChange)
                    .lockedCount(availableCount)
                    .build();
        }

        updateLockedCount(logicRepositoryId, sku, actualLocked, orderCode, orderType, storage);

        return result;
    }

    private List<LocationStorage> getLocationStorageByLogicRepoId(Integer logicRepositoryId) {
        LambdaQueryWrapper<LocationStorage> wrapper = new LambdaQueryWrapper<LocationStorage>()
                .eq(LocationStorage::getLogicRepositoryId, logicRepositoryId);
        return locationStorageService.getBaseMapper().selectList(wrapper);
    }

    private void updateLockedCount(Integer logicRepositoryId, String sku, int productCountChange, String orderCode, Integer orderType, LogicRepositoryStorage storage) {
        LambdaUpdateWrapper<LogicRepositoryStorage> wrapper = new LambdaUpdateWrapper<LogicRepositoryStorage>()
                .eq(LogicRepositoryStorage::getLogicRepositoryId, logicRepositoryId)
                .eq(LogicRepositoryStorage::getSku, sku)
                .set(LogicRepositoryStorage::getLockedCount, storage.getLockedCount() + productCountChange);
        baseMapper.update(wrapper);
        repositoryStorageService.updateLockedCount(storage.getRepositoryId(), sku, productCountChange, orderCode, orderType);
//        Logging logging = Logging.builder()
//                .orderType(orderType)
//                .orderCode(orderCode)
//                .logicRepositoryId(logicRepositoryId)
//                .repositoryId(storage.getRepositoryId())
//                .result(1)
//                .sku(sku)
//                .operatedStorageCount(productCountChange)
//                .build();
//
//        loggingService.createLog(logging);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean batchUpdateStock(List<LogicRepositoryStorage> storageList) {
        if (storageList == null || storageList.isEmpty()) {
            return true;
        }

        for (LogicRepositoryStorage storage : storageList) {
            LogicRepositoryStorage existing = getByLogicRepoAndSku(
                    storage.getLogicRepositoryId(),
                    storage.getSku()
            );

            if (existing != null) {
                baseMapper.updateStock(
                        existing.getId(),
                        storage.getProductCount(),
                        storage.getLockedCount()
                );
            } else {
                // 新增库存记录
                save(storage);
            }
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean removeLogicRepositoryStorageById(Integer id) {
        // 这里仅作逻辑删除演示
        return removeById(id);
    }

    @Override
    public void updateUnlockCount(Integer logicRepositoryId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        LogicRepositoryStorage logicRepositoryStorage = this.getByLogicRepoAndSku(logicRepositoryId, sku);

        LambdaUpdateWrapper<LogicRepositoryStorage> wrapper = new LambdaUpdateWrapper<LogicRepositoryStorage>()
                .eq(LogicRepositoryStorage::getLogicRepositoryId, logicRepositoryId)
                .eq(LogicRepositoryStorage::getSku, sku)
                .set(LogicRepositoryStorage::getLockedCount, logicRepositoryStorage.getLockedCount() - unlockCount);

        this.baseMapper.update(wrapper);

        this.repositoryStorageService.updateUnlockCount(
                logicRepositoryStorage.getRepositoryId(), sku, unlockCount, orderId, orderCode, orderType, orderDetailId
        );

//        Logging logging = Logging.builder()
//                .logicRepositoryId(logicRepositoryStorage.getLogicRepositoryId())
//                .repositoryId(logicRepositoryStorage.getRepositoryId())
//                .afterQuantity(logicRepositoryStorage.getAvailableCount() + unlockCount)
//                .beforeQuantity(logicRepositoryStorage.getAvailableCount())
//                .orderCode(orderCode)
//                .orderType(orderType)
//                .sku(logicRepositoryStorage.getSku())
//                .operatedStorageCount(unlockCount)
//                .result(1)
//                .build();
//        loggingService.createLog(logging);
    }

    @Autowired
    private PreAllocationResultMapper preAllocationResultMapper;
    @Autowired
    private PreOccupationResultMapper preOccupationResultMapper;

    @Override
    public void removeStorage(Integer logicRepositoryId, String sku, int count, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        LogicRepositoryStorage logicRepositoryStorage = this.getByLogicRepoAndSku(logicRepositoryId, sku);
        Integer productCount = logicRepositoryStorage.getProductCount();
        Integer lockedCount = logicRepositoryStorage.getLockedCount();
        if (count > productCount) {
            throw new BusinessException(ErrorCode.FAIL, "逻辑仓库存不足，无法扣减库存");
        }

        Integer repositoryId = logicRepositoryStorage.getRepositoryId();
        Repository repository = this.repositoryService.getById(repositoryId);
        Integer lockMode = repository.getLockMode();

        if (lockMode == 1) {
            // 查预占锁定数量
            List<PreOccupationResult> preOccupationResults = preOccupationResultMapper.selectList(
                    new LambdaQueryWrapper<PreOccupationResult>()
                            .eq(PreOccupationResult::getRepositoryId, repositoryId)
                            .eq(PreOccupationResult::getLogicRepositoryId, logicRepositoryId)
                            .eq(PreOccupationResult::getSku, sku)
                            .eq(PreOccupationResult::getOrderId, orderId)
                            .eq(PreOccupationResult::getOrderDetailId, orderDetailId)
            );

            int sum = preOccupationResults.stream().map(PreOccupationResult::getPreOccupiedCount).mapToInt(Integer::intValue).sum();
            if (sum < count) {
                throw new BusinessException(ErrorCode.FAIL, "逻辑仓出库数量大于锁定数量，禁止出库");
            }
        } else {
            // 查预配锁定数量
            List<PreAllocationResult> preOccupationResults = preAllocationResultMapper.selectList(
                    new LambdaQueryWrapper<PreAllocationResult>()
                            .eq(PreAllocationResult::getRepositoryId, repositoryId)
                            .eq(PreAllocationResult::getLogicRepositoryId, logicRepositoryId)
                            .eq(PreAllocationResult::getSku, sku)
                            .eq(PreAllocationResult::getOrderId, orderId)
                            .eq(PreAllocationResult::getOrderDetailId, orderDetailId)
            );

            int sum = preOccupationResults.stream().map(PreAllocationResult::getPreAllocatedCount).mapToInt(Integer::intValue).sum();
            if (sum < count) {
                throw new BusinessException(ErrorCode.FAIL, "逻辑仓出库数量大于锁定数量，禁止出库");
            }
        }

        this.baseMapper.update(
                new LambdaUpdateWrapper<LogicRepositoryStorage>()
                        .eq(LogicRepositoryStorage::getId, logicRepositoryStorage.getId())
                        .eq(LogicRepositoryStorage::getSku, sku)
                        .eq(LogicRepositoryStorage::getLogicRepositoryId, logicRepositoryId)
                        // 减锁定库存
                        .set(LogicRepositoryStorage::getLockedCount, lockedCount - count)
                        // 总库存要扣减
                        .set(LogicRepositoryStorage::getProductCount, productCount - count)
        );

        // 扣减库存，记录流水
        Logging logging = Logging.builder()
                .logicRepositoryId(logicRepositoryStorage.getLogicRepositoryId())
                .repositoryId(logicRepositoryStorage.getRepositoryId())
                .afterQuantity(logicRepositoryStorage.getAvailableCount() - count)
                .beforeQuantity(logicRepositoryStorage.getAvailableCount())
                .orderCode(orderCode)
                .orderType(orderType)
                .sku(logicRepositoryStorage.getSku())
                .operatedStorageCount(-count)
                .result(1)
                .build();
        loggingService.createLog(logging);

        this.repositoryStorageService.removeStorage(logicRepositoryStorage.getRepositoryId(), sku, count, orderId, orderCode, orderType, orderDetailId);
    }
}
