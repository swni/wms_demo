package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.*;
import com.shendu.wms.mapper.PreAllocationResultMapper;
import com.shendu.wms.mapper.PreOccupationResultMapper;
import com.shendu.wms.mapper.RepositoryStorageMapper;
import com.shendu.wms.service.LoggingService;
import com.shendu.wms.service.RepositoryService;
import com.shendu.wms.service.RepositoryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepositoryStorageServiceImpl extends ServiceImpl<RepositoryStorageMapper, RepositoryStorage>
        implements RepositoryStorageService {

    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private LoggingService loggingService;

    @Override
    public IPage<RepositoryStorage> selectPage(Page<RepositoryStorage> page, RepositoryStorage queryEntity) {
        LambdaQueryWrapper<RepositoryStorage> wrapper = new LambdaQueryWrapper<>();

        if (queryEntity != null) {
            if (queryEntity.getRepositoryId() != null) {
                wrapper.eq(RepositoryStorage::getRepositoryId, queryEntity.getRepositoryId());
            }
            if (queryEntity.getSku() != null) {
                wrapper.like(RepositoryStorage::getSku, queryEntity.getSku());
            }
        }

        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<RepositoryStorage> getByRepositoryId(Integer repositoryId) {
        return baseMapper.selectByRepositoryId(repositoryId);
    }

    @Override
    public RepositoryStorage getByRepoAndSku(Integer repositoryId, String sku) {
        return baseMapper.selectByRepoAndSku(repositoryId, sku);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveRepositoryStorage(RepositoryStorage storage) {
        // 1. 验证物理仓库存在性
        Repository repository = repositoryService.getById(storage.getRepositoryId());
        if (repository == null || repository.getDeleted() == 1) {
            throw new RuntimeException("物理仓库不存在或已被删除");
        }

        // 2. 验证SKU格式
        if (!storage.getSku().contains("#")) {
            throw new RuntimeException("SKU格式不正确，必须包含#分隔符");
        }

        // 3. 验证库存记录是否已存在
        RepositoryStorage existing = getByRepoAndSku(
                storage.getRepositoryId(),
                storage.getSku()
        );
        if (existing != null) {
            throw new RuntimeException("该物理仓库中已存在此商品的库存记录: " + storage.getSku());
        }

        // 4. 验证库存数量约束
        if (storage.getLockedCount() > storage.getProductCount()) {
            throw new RuntimeException("锁定数量不能大于总库存数量");
        }

        return save(storage);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateStock(Integer repositoryId, String sku, int productCountChange, int lockedCountChange) {
        // 1. 查询库存记录
        RepositoryStorage storage = getByRepoAndSku(repositoryId, sku);
        if (storage == null) {
            // 如果是新增库存且变动为正数，则创建新记录
            if (productCountChange > 0 && lockedCountChange == 0) {
                Repository repository = repositoryService.getById(repositoryId);
                if (repository == null) {
                    throw new RuntimeException("物理仓库不存在");
                }

                storage = new RepositoryStorage();
                storage.setRepositoryId(repositoryId);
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
    public boolean batchUpdateStock(List<RepositoryStorage> storageList) {
        if (storageList == null || storageList.isEmpty()) {
            return true;
        }

        for (RepositoryStorage storage : storageList) {
            RepositoryStorage existing = getByRepoAndSku(
                    storage.getRepositoryId(),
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
    public boolean removeRepositoryStorageById(Integer id) {
        // 实际业务中通常不删除库存记录，而是通过调整数量为0来处理
        // 这里仅作逻辑删除演示
        return removeById(id);
    }

    @Override
    public void updateLockedCount(Integer repositoryId, String sku, int productCountChange, String orderCode, Integer orderType) {
        RepositoryStorage repositoryStorage = this.baseMapper.selectByRepoAndSku(repositoryId, sku);
        LambdaUpdateWrapper<RepositoryStorage> wrapper = new LambdaUpdateWrapper<RepositoryStorage>()
                .eq(RepositoryStorage::getRepositoryId, repositoryId)
                .eq(RepositoryStorage::getSku, sku)
                .set(RepositoryStorage::getLockedCount, repositoryStorage.getLockedCount() + productCountChange);
        // 更新锁定数量，库存数量不变
        this.baseMapper.update(wrapper);
        // 记录流水日志
//        Logging logging = Logging.builder()
//                .repositoryId(repositoryId)
//                .sku(sku)
//                .operatedStorageCount(productCountChange)
//                .orderType(orderType)
//                .orderCode(orderCode)
//                .result(1)
//                .beforeQuantity(repositoryStorage.getAvailableCount())
//                .afterQuantity(repositoryStorage.getAvailableCount() - productCountChange)
//                .build();
//        loggingService.createLog(logging);
    }

    @Override
    public void updateUnlockCount(Integer repositoryId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        RepositoryStorage repositoryStorage = this.getByRepoAndSku(repositoryId, sku);

        LambdaUpdateWrapper<RepositoryStorage> wrapper = new LambdaUpdateWrapper<RepositoryStorage>()
                .eq(RepositoryStorage::getRepositoryId, repositoryId)
                .eq(RepositoryStorage::getSku, sku)
                .set(RepositoryStorage::getLockedCount, repositoryStorage.getLockedCount() - unlockCount);

        this.baseMapper.update(wrapper);

//        Logging logging = Logging.builder()
//                .repositoryId(repositoryStorage.getRepositoryId())
//                .afterQuantity(repositoryStorage.getAvailableCount() + unlockCount)
//                .beforeQuantity(repositoryStorage.getAvailableCount())
//                .orderCode(orderCode)
//                .orderType(orderType)
//                .sku(repositoryStorage.getSku())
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
    public void removeStorage(Integer repositoryId, String sku, int count, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId) {
        RepositoryStorage repositoryStorage = this.getByRepoAndSku(repositoryId, sku);
        Integer productCount = repositoryStorage.getProductCount();
        Integer lockedCount = repositoryStorage.getLockedCount();
        if (count > productCount) {
            throw new BusinessException(ErrorCode.FAIL, "实体仓库存不足，无法扣减库存");
        }

        Repository repository = this.repositoryService.getById(repositoryId);
        Integer lockMode = repository.getLockMode();

        if (lockMode == 1) {
            // 查预占锁定数量
            List<PreOccupationResult> preOccupationResults = preOccupationResultMapper.selectList(
                    new LambdaQueryWrapper<PreOccupationResult>()
                            .eq(PreOccupationResult::getRepositoryId, repositoryId)
                            .eq(PreOccupationResult::getSku, sku)
                            .eq(PreOccupationResult::getOrderId, orderId)
                            .eq(PreOccupationResult::getOrderDetailId, orderDetailId)
            );

            int sum = preOccupationResults.stream().map(PreOccupationResult::getPreOccupiedCount).mapToInt(Integer::intValue).sum();
            if (sum < count) {
                throw new BusinessException(ErrorCode.FAIL, "实体仓出库数量大于锁定数量，禁止出库");
            }
        } else {
            // 查预配锁定数量
            List<PreAllocationResult> preOccupationResults = preAllocationResultMapper.selectList(
                    new LambdaQueryWrapper<PreAllocationResult>()
                            .eq(PreAllocationResult::getRepositoryId, repositoryId)
                            .eq(PreAllocationResult::getSku, sku)
                            .eq(PreAllocationResult::getOrderId, orderId)
                            .eq(PreAllocationResult::getOrderDetailId, orderDetailId)
            );

            int sum = preOccupationResults.stream().map(PreAllocationResult::getPreAllocatedCount).mapToInt(Integer::intValue).sum();
            if (sum < count) {
                throw new BusinessException(ErrorCode.FAIL, "实体仓出库数量大于锁定数量，禁止出库");
            }
        }

        // 扣库存
        this.baseMapper.update(
                new LambdaUpdateWrapper<RepositoryStorage>()
                        .eq(RepositoryStorage::getId, repositoryStorage.getId())
                        .eq(RepositoryStorage::getSku, sku)
                        .eq(RepositoryStorage::getRepositoryId, repositoryId)
                        // 减锁定库存
                        .set(RepositoryStorage::getLockedCount, lockedCount - count)
                        // 总库存要扣减
                        .set(RepositoryStorage::getProductCount, productCount - count)
        );

        // 扣减库存，记录流水
        Logging logging = Logging.builder()
                .repositoryId(repositoryStorage.getRepositoryId())
                .afterQuantity(repositoryStorage.getAvailableCount() - count)
                .beforeQuantity(repositoryStorage.getAvailableCount())
                .orderCode(orderCode)
                .orderType(orderType)
                .sku(repositoryStorage.getSku())
                .operatedStorageCount(-count)
                .result(1)
                .build();
        loggingService.createLog(logging);

    }
}
