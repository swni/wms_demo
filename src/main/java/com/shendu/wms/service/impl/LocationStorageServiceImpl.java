package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.*;
import com.shendu.wms.mapper.LocationStorageMapper;
import com.shendu.wms.mapper.PreAllocationResultMapper;
import com.shendu.wms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocationStorageServiceImpl extends ServiceImpl<LocationStorageMapper, LocationStorage>
        implements LocationStorageService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private LogicRepositoryService logicRepositoryService;

    @Autowired
    private StorageLocationService storageLocationService;
    @Autowired
    private LoggingService loggingService;

    @Override
    public IPage<LocationStorage> selectPage(Page<LocationStorage> page, LocationStorage queryEntity) {
        LambdaQueryWrapper<LocationStorage> wrapper = new LambdaQueryWrapper<>();

        if (queryEntity != null) {
            if (queryEntity.getRepositoryId() != null) {
                wrapper.eq(LocationStorage::getRepositoryId, queryEntity.getRepositoryId());
            }
            if (queryEntity.getLogicRepositoryId() != null) {
                wrapper.eq(LocationStorage::getLogicRepositoryId, queryEntity.getLogicRepositoryId());
            }
            if (queryEntity.getStorageLocationId() != null) {
                wrapper.eq(LocationStorage::getStorageLocationId, queryEntity.getStorageLocationId());
            }
            if (queryEntity.getSku() != null) {
                wrapper.like(LocationStorage::getSku, queryEntity.getSku());
            }
        }

        wrapper.orderByAsc(LocationStorage::getStorageLocationId)
                .orderByAsc(LocationStorage::getSku);

        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<LocationStorage> getByStorageLocationId(Integer storageLocationId) {
        return baseMapper.selectByStorageLocationId(storageLocationId);
    }

    @Override
    public List<LocationStorage> getByLogicRepositoryId(Integer logicRepositoryId) {
        return baseMapper.selectByLogicRepositoryId(logicRepositoryId);
    }

    @Override
    public LocationStorage getByLocationAndSku(Integer storageLocationId, String sku) {
        return baseMapper.selectByLocationAndSku(storageLocationId, sku);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveLocationStorage(LocationStorage storage) {
        // 1. 验证物理仓库存在性
        Repository repository = repositoryService.getById(storage.getRepositoryId());
        if (repository == null || repository.getDeleted() == 1) {
            throw new RuntimeException("物理仓库不存在或已被删除");
        }

        // 2. 验证逻辑仓库存在性及归属
        LogicRepository logicRepo = logicRepositoryService.getById(storage.getLogicRepositoryId());
        if (logicRepo == null || logicRepo.getDeleted() == 1) {
            throw new RuntimeException("逻辑仓库不存在或已被删除");
        }
        if (!logicRepo.getRepositoryId().equals(storage.getRepositoryId())) {
            throw new RuntimeException("逻辑仓库不属于指定的物理仓库");
        }

        // 3. 验证库位存在性及归属
        StorageLocation location = storageLocationService.getById(storage.getStorageLocationId());
        if (location == null || location.getDeleted() == 1) {
            throw new RuntimeException("库位不存在或已被删除");
        }
        if (!location.getLogicRepositoryId().equals(storage.getLogicRepositoryId())) {
            throw new RuntimeException("库位不属于指定的逻辑仓库");
        }

        // 4. 验证SKU格式
        if (!storage.getSku().contains("#")) {
            throw new RuntimeException("SKU格式不正确，必须包含#分隔符");
        }

        // 5. 验证库存记录是否已存在
        LocationStorage existing = getByLocationAndSku(
                storage.getStorageLocationId(),
                storage.getSku()
        );
        if (existing != null) {
            throw new RuntimeException("该库位中已存在此商品的库存记录: " + storage.getSku());
        }

        // 6. 验证库存数量约束
        if (storage.getLockedCount() > storage.getProductCount()) {
            throw new RuntimeException("锁定数量不能大于总库存数量");
        }

        return save(storage);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateStock(Integer storageLocationId, String sku, int productCountChange, int lockedCountChange) {
        // 1. 查询库存记录
        LocationStorage storage = getByLocationAndSku(storageLocationId, sku);
        if (storage == null) {
            // 如果是新增库存且变动为正数，则创建新记录
            if (productCountChange > 0 && lockedCountChange == 0) {
                StorageLocation location = storageLocationService.getById(storageLocationId);
                if (location == null) {
                    throw new RuntimeException("库位不存在");
                }

                LogicRepository logicRepo = logicRepositoryService.getById(location.getLogicRepositoryId());
                if (logicRepo == null) {
                    throw new RuntimeException("逻辑仓库不存在");
                }

                storage = new LocationStorage();
                storage.setRepositoryId(logicRepo.getRepositoryId());
                storage.setLogicRepositoryId(location.getLogicRepositoryId());
                storage.setStorageLocationId(storageLocationId);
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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean batchUpdateStock(List<LocationStorage> storageList) {
        if (storageList == null || storageList.isEmpty()) {
            return true;
        }

        for (LocationStorage storage : storageList) {
            LocationStorage existing = getByLocationAndSku(
                    storage.getStorageLocationId(),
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
    public boolean removeLocationStorageById(Integer id) {
        // 实际业务中通常不删除库存记录，而是通过调整数量为0来处理
        // 这里仅作逻辑删除演示
        return removeById(id);
    }

    @Autowired
    private LogicRepositoryStorageService logicRepositoryStorageService;

    @Override
    public void updateLockedCount(LocationStorage locationStorage, int productCountChange, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        if (productCountChange > locationStorage.getAvailableCount()) {
            productCountChange = locationStorage.getAvailableCount();
        }
        LocationStorage storage = this.getById(locationStorage.getId());
        LambdaUpdateWrapper<LocationStorage> wrapper = new LambdaUpdateWrapper<LocationStorage>()
                .eq(LocationStorage::getStorageLocationId, locationStorage.getStorageLocationId())
                .eq(LocationStorage::getSku, locationStorage.getSku())
                .set(LocationStorage::getLockedCount, storage.getLockedCount() + productCountChange);

        this.baseMapper.update(wrapper);
        // 同步逻辑仓库库存
        this.logicRepositoryStorageService.updateStorage(locationStorage.getLogicRepositoryId(),
                locationStorage.getSku(), productCountChange, orderId, orderCode, orderType, orderDetailId);

//        Logging logging = Logging.builder()
//                .logicRepositoryId(locationStorage.getLogicRepositoryId())
//                .repositoryId(locationStorage.getRepositoryId())
//                .storageLocationId(locationStorage.getStorageLocationId())
//                .afterQuantity(locationStorage.getAvailableCount() - productCountChange)
//                .beforeQuantity(locationStorage.getAvailableCount())
//                .orderCode(orderCode)
//                .orderType(orderType)
//                .sku(locationStorage.getSku())
//                .operatedStorageCount(productCountChange)
//                .result(1)
//                .build();
//        loggingService.createLog(logging);
    }


    @Override
    public void updateUnlockCount(Integer storageLocationId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {

        LocationStorage locationStorage = this.getByLocationAndSku(storageLocationId, sku);


        LambdaUpdateWrapper<LocationStorage> wrapper = new LambdaUpdateWrapper<LocationStorage>()
                .eq(LocationStorage::getStorageLocationId, storageLocationId)
                .eq(LocationStorage::getSku, sku)
                .set(LocationStorage::getLockedCount, locationStorage.getLockedCount() - unlockCount);

        this.baseMapper.update(wrapper);

        this.logicRepositoryStorageService.updateUnlockCount(
                locationStorage.getLogicRepositoryId(), sku, unlockCount, orderId, orderCode, orderType, orderDetailId
        );

//        Logging logging = Logging.builder()
//                .logicRepositoryId(locationStorage.getLogicRepositoryId())
//                .repositoryId(locationStorage.getRepositoryId())
//                .storageLocationId(locationStorage.getStorageLocationId())
//                .afterQuantity(locationStorage.getAvailableCount() + unlockCount)
//                .beforeQuantity(locationStorage.getAvailableCount())
//                .orderCode(orderCode)
//                .orderType(orderType)
//                .sku(locationStorage.getSku())
//                .operatedStorageCount(unlockCount)
//                .result(1)
//                .build();
//        loggingService.createLog(logging);
    }

    @Autowired
    private PreAllocationResultMapper preAllocationResultMapper;

    @Override
    public void removeStorage(Integer storageLocationId, String sku, int count, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        LocationStorage locationStorage = this.getByLocationAndSku(storageLocationId, sku);
        if (locationStorage == null) throw new BusinessException(ErrorCode.FAIL, "未查到对应库位库存");
        Integer productCount = locationStorage.getProductCount();
        Integer lockedCount = locationStorage.getLockedCount();
        if (count > productCount) {
            throw new BusinessException(ErrorCode.FAIL, "库位库存不足，无法扣减库存");
        }

        Integer repositoryId = locationStorage.getRepositoryId();
        Repository repository = this.repositoryService.getById(repositoryId);
        Integer lockMode = repository.getLockMode();
        // 只有预配会锁定库存
        if (lockMode == 2) {
            // 订单详情在预配时，一个库位同SKU有两种情况，库存充足，扣一次，库存不足，扣一次，只会有一条记录
            PreAllocationResult preAllocationResult = this.preAllocationResultMapper.selectOne(
                    new LambdaQueryWrapper<PreAllocationResult>()
                            .eq(PreAllocationResult::getStorageLocationId, storageLocationId)
                            .eq(PreAllocationResult::getSku, sku)
                            .eq(PreAllocationResult::getOrderId, orderId)
                            .eq(PreAllocationResult::getOrderDetailId, orderDetailId)
            );
            Integer preAllocatedCount = preAllocationResult.getPreAllocatedCount();

            if (preAllocatedCount < count) {
                throw new BusinessException(ErrorCode.FAIL, "库位库存出库，出库数量大于预配数量，禁止出库");
            }

            this.baseMapper.update(
                    new LambdaUpdateWrapper<LocationStorage>()
                            .eq(LocationStorage::getId, locationStorage.getId())
                            .eq(LocationStorage::getSku, sku)
                            .eq(LocationStorage::getStorageLocationId, storageLocationId)
                            // 没有预配，不减锁定库存
                            .set(preAllocatedCount != 0, LocationStorage::getLockedCount, lockedCount - count)
                            // 总库存要扣减
                            .set(LocationStorage::getProductCount, productCount - count)
            );

            // 扣减库存，记录流水
            Logging logging = Logging.builder()
                    .logicRepositoryId(locationStorage.getLogicRepositoryId())
                    .repositoryId(locationStorage.getRepositoryId())
                    .storageLocationId(locationStorage.getStorageLocationId())
                    .afterQuantity(locationStorage.getAvailableCount() - count)
                    .beforeQuantity(locationStorage.getAvailableCount())
                    .orderCode(orderCode)
                    .orderType(orderType)
                    .sku(locationStorage.getSku())
                    .operatedStorageCount(-count)
                    .result(1)
                    .build();
            loggingService.createLog(logging);
        }

        this.logicRepositoryStorageService.removeStorage(locationStorage.getLogicRepositoryId(), sku, count, orderId, orderCode, orderType, orderDetailId);
    }
}
