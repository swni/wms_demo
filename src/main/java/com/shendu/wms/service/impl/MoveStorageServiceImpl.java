package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.Result;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.LocationStorage;
import com.shendu.wms.entity.MoveStorage;
import com.shendu.wms.entity.MoveStorageDetail;
import com.shendu.wms.mapper.LocationStorageMapper;
import com.shendu.wms.mapper.MoveStorageDetailMapper;
import com.shendu.wms.mapper.MoveStorageMapper;
import com.shendu.wms.service.LocationStorageService;
import com.shendu.wms.service.MoveStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 移位单Service实现类
 */
@Service
public class MoveStorageServiceImpl extends ServiceImpl<MoveStorageMapper, MoveStorage> implements MoveStorageService {

    @Autowired
    private MoveStorageMapper moveStorageMapper;

    @Autowired
    private MoveStorageDetailMapper moveStorageDetailMapper;

    @Override
    public Result<List<MoveStorage>> getAllMoveStorages() {
        try {
            List<MoveStorage> moveStorages = moveStorageMapper.selectList(null);
            // 加载明细
            loadMoveStorageDetails(moveStorages);
            return Result.success(moveStorages);
        } catch (Exception e) {
            return Result.error("获取移位单列表失败: " + e.getMessage());
        }
    }

    @Override
    public Result<MoveStorage> getMoveStorageById(Integer id) {
        try {
            MoveStorage moveStorage = moveStorageMapper.selectById(id);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 加载明细
            loadMoveStorageDetails(moveStorage);
            return Result.success(moveStorage);
        } catch (Exception e) {
            return Result.error("获取移位单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<MoveStorage> getMoveStorageByCode(String code) {
        try {
            MoveStorage moveStorage = moveStorageMapper.selectByCode(code);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 加载明细
            loadMoveStorageDetails(moveStorage);
            return Result.success(moveStorage);
        } catch (Exception e) {
            return Result.error("获取移位单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<List<MoveStorage>> getMoveStoragesByRepositoryAndStatus(Integer repositoryId, Integer status) {
        try {
            if (repositoryId == null || status == null) {
                return Result.error("仓库ID和状态不能为空");
            }

            List<MoveStorage> moveStorages = moveStorageMapper.selectByRepositoryAndStatus(repositoryId, status);
            // 加载明细
            loadMoveStorageDetails(moveStorages);
            return Result.success(moveStorages);
        } catch (Exception e) {
            return Result.error("获取移位单列表失败: " + e.getMessage());
        }
    }

    @Autowired
    private LocationStorageService locationStorageService;
    @Autowired
    private LocationStorageMapper locationStorageMapper;

    @Override
    @Transactional
    public Result<MoveStorage> createMoveStorage(MoveStorage moveStorage) {
        try {
            // 验证必填字段
            if (moveStorage.getRepositoryId() == null) {
                return Result.error("仓库ID不能为空");
            }

            // 生成移位单号
            String code = "MOVE" + System.currentTimeMillis() +
                    UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            moveStorage.setMoveStorageCode(code);

            // 默认状态为待执行
            if (moveStorage.getStatus() == null) {
                moveStorage.setStatus(1);
            }

            // 设置时间和操作人
            LocalDateTime now = LocalDateTime.now();
            moveStorage.setCreateAt(now);
            moveStorage.setUpdateAt(now);
            if (moveStorage.getCreateBy() == null) {
                moveStorage.setCreateBy("system");
            }
            if (moveStorage.getUpdateBy() == null) {
                moveStorage.setUpdateBy("system");
            }

            // 保存移位单
            moveStorageMapper.insert(moveStorage);

            // 处理明细
            List<MoveStorageDetail> details = moveStorage.getDetails();
            if (details != null && !details.isEmpty()) {
                for (MoveStorageDetail detail : details) {
                    // 验证明细必填字段
                    Integer fromLogicRepoId = detail.getFromLogicRepoId();
                    Integer toLogicRepoId = detail.getToLogicRepoId();
                    if (fromLogicRepoId == null || toLogicRepoId == null) {
                        throw new RuntimeException("移出/移入逻辑仓库ID不能为空");
                    }
                    Integer fromStorageLocationId = detail.getFromStorageLocationId();
                    Integer toStorageLocationId = detail.getToStorageLocationId();
                    if (fromStorageLocationId == null || toStorageLocationId == null) {
                        throw new RuntimeException("移出/移入库位ID不能为空");
                    }
                    String sku = detail.getSku();
                    if (sku == null || sku.trim().isEmpty()) {
                        throw new RuntimeException("SKU不能为空");
                    }
                    Integer moveCount = detail.getMoveCount();
                    if (moveCount == null || moveCount <= 0) {
                        throw new RuntimeException("移位数量必须大于0");
                    }

                    // 设置明细关联的移位单ID
                    detail.setMoveStorageId(moveStorage.getId());

                    // 设置时间和操作人
                    detail.setCreateAt(now);
                    detail.setUpdateAt(now);
                    detail.setCreateBy(moveStorage.getCreateBy());
                    detail.setUpdateBy(moveStorage.getUpdateBy());
                }

                // 批量插入明细
                moveStorageDetailMapper.batchInsert(details);
            } else {
                return Result.error("移位单明细不能为空");
            }

            // 重新加载完整信息
            MoveStorage created = moveStorageMapper.selectById(moveStorage.getId());
            loadMoveStorageDetails(created);

            return Result.success(created);
        } catch (Exception e) {
            throw new RuntimeException("创建移位单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<MoveStorage> updateMoveStorage(MoveStorage moveStorage) {
        try {
            if (moveStorage.getId() == null) {
                return Result.error("移位单ID不能为空");
            }

            MoveStorage existing = moveStorageMapper.selectById(moveStorage.getId());
            if (existing == null) {
                return Result.error("移位单不存在");
            }

            // 已完成或已取消的移位单不允许修改
            if (existing.getStatus() == 2 || existing.getStatus() == 3) {
                return Result.error("已完成或已取消的移位单不允许修改");
            }

            // 不允许修改单号和仓库ID
            moveStorage.setMoveStorageCode(existing.getMoveStorageCode());
            moveStorage.setRepositoryId(existing.getRepositoryId());

            // 更新时间
            moveStorage.setUpdateAt(LocalDateTime.now());
            if (moveStorage.getUpdateBy() == null) {
                moveStorage.setUpdateBy("system");
            }

            // 更新主单
            moveStorageMapper.updateById(moveStorage);

            // 处理明细
            List<MoveStorageDetail> details = moveStorage.getDetails();
            if (details != null && !details.isEmpty()) {
                // 先删除原有明细
                List<MoveStorageDetail> oldDetails = moveStorageDetailMapper.selectByMoveStorageId(moveStorage.getId());
                for (MoveStorageDetail old : oldDetails) {
                    moveStorageDetailMapper.deleteById(old.getId());
                }

                // 新增明细
                LocalDateTime now = LocalDateTime.now();
                for (MoveStorageDetail detail : details) {
                    // 验证明细必填字段
                    if (detail.getFromLogicRepoId() == null || detail.getToLogicRepoId() == null) {
                        throw new RuntimeException("移出/移入逻辑仓库ID不能为空");
                    }
                    if (detail.getFromStorageLocationId() == null || detail.getToStorageLocationId() == null) {
                        throw new RuntimeException("移出/移入库位ID不能为空");
                    }
                    if (detail.getSku() == null || detail.getSku().trim().isEmpty()) {
                        throw new RuntimeException("SKU不能为空");
                    }
                    if (detail.getMoveCount() == null || detail.getMoveCount() <= 0) {
                        throw new RuntimeException("移位数量必须大于0");
                    }

                    // 设置明细关联的移位单ID
                    detail.setMoveStorageId(moveStorage.getId());
                    detail.setId(null); // 确保是新增

                    // 设置时间和操作人
                    detail.setCreateAt(now);
                    detail.setUpdateAt(now);
                    detail.setCreateBy(moveStorage.getUpdateBy());
                    detail.setUpdateBy(moveStorage.getUpdateBy());
                }

                // 批量插入明细
                moveStorageDetailMapper.batchInsert(details);
            }

            // 重新加载完整信息
            MoveStorage updated = moveStorageMapper.selectById(moveStorage.getId());
            loadMoveStorageDetails(updated);

            return Result.success(updated);
        } catch (Exception e) {
            throw new RuntimeException("更新移位单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<MoveStorage> updateStatus(Integer id, Integer status) {
        try {
            if (id == null || status == null) {
                return Result.error("ID和状态不能为空");
            }

            // 验证状态是否合法
            if (status < 1 || status > 3) {
                return Result.error("无效的状态值，合法值：1-待执行，2-已完成，3-已取消");
            }

            MoveStorage moveStorage = moveStorageMapper.selectById(id);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 状态流转验证
            if (moveStorage.getStatus() == 2 && status != 2) {
                return Result.error("已完成的移位单不能更改状态");
            }
            if (moveStorage.getStatus() == 3 && status != 3) {
                return Result.error("已取消的移位单不能更改状态");
            }

            // 如果是标记为已完成，这里可以添加实际的库存移位逻辑

            // 更新状态
            moveStorage.setStatus(status);
            moveStorage.setUpdateAt(LocalDateTime.now());
            moveStorage.setUpdateBy("system");
            moveStorageMapper.updateById(moveStorage);

            // 加载明细
            loadMoveStorageDetails(moveStorage);

            return Result.success(moveStorage);
        } catch (Exception e) {
            throw new RuntimeException("更新移位单状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> deleteMoveStorage(Integer id) {
        try {
            if (id == null) {
                return Result.error("ID不能为空");
            }

            MoveStorage moveStorage = moveStorageMapper.selectById(id);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 只有待执行状态的移位单可以删除
            if (moveStorage.getStatus() != 1) {
                return Result.error("只有待执行状态的移位单可以删除");
            }

            // 先删除明细
            List<MoveStorageDetail> details = moveStorageDetailMapper.selectByMoveStorageId(id);
            for (MoveStorageDetail detail : details) {
                moveStorageDetailMapper.deleteById(detail.getId());
            }

            // 再删除主单
            moveStorageMapper.deleteById(id);
            return Result.success(true);
        } catch (Exception e) {
            throw new RuntimeException("删除移位单失败: " + e.getMessage());
        }
    }

    @Override
    public Result<Map<String, Object>> getMoveStorageWithDetails(Integer id) {
        try {
            if (id == null) {
                return Result.error("ID不能为空");
            }

            MoveStorage moveStorage = moveStorageMapper.selectById(id);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 获取明细
            List<MoveStorageDetail> details = moveStorageDetailMapper.selectByMoveStorageId(id);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("moveStorage", moveStorage);
            result.put("details", details);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取移位单及明细失败: " + e.getMessage());
        }
    }

    /**
     * 为单个移位单加载明细
     */
    private void loadMoveStorageDetails(MoveStorage moveStorage) {
        if (moveStorage != null) {
            List<MoveStorageDetail> details = moveStorageDetailMapper.selectByMoveStorageId(moveStorage.getId());
            moveStorage.setDetails(details);
        }
    }

    /**
     * 为多个移位单加载明细
     */
    private void loadMoveStorageDetails(List<MoveStorage> moveStorages) {
        if (moveStorages != null && !moveStorages.isEmpty()) {
            for (MoveStorage moveStorage : moveStorages) {
                loadMoveStorageDetails(moveStorage);
            }
        }
    }

    @Override
    public void lockMoveStorage(MoveStorage moveStorage) {
        Integer moveStorageId = moveStorage.getId();
        MoveStorage realMoveStorage = this.baseMapper.selectById(moveStorageId);
        this.loadMoveStorageDetails(realMoveStorage);
        Integer status = realMoveStorage.getStatus();
        if (status != 1) {
            throw new BusinessException(ErrorCode.FAIL, "只有待锁定状态的移位单才可以执行锁定操作");
        }
        LocalDateTime now = LocalDateTime.now();

        for (MoveStorageDetail detail : realMoveStorage.getDetails()) {
            Integer fromStorageLocationId = detail.getFromStorageLocationId();
            Integer toStorageLocationId = detail.getToStorageLocationId();
            String sku = detail.getSku();
            Integer moveCount = detail.getMoveCount();
            LocationStorage fromLocation = this.locationStorageService.getByLocationAndSku(fromStorageLocationId, sku);
            LocationStorage toLocation = this.locationStorageService.getByLocationAndSku(toStorageLocationId, sku);
            Integer availableCount = fromLocation.getAvailableCount();
            if (moveCount > availableCount) {
                throw new BusinessException(ErrorCode.FAIL, "移出库位库存不足");
            }

            // LocationStorage locationStorage, int productCountChange, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId
            this.locationStorageService.updateLockedCount(fromLocation, moveCount, moveStorageId, moveStorage.getMoveStorageCode(), 3, detail.getId());
            this.moveStorageDetailMapper.update(
                    new LambdaUpdateWrapper<MoveStorageDetail>()
                            .eq(MoveStorageDetail::getId, detail.getId())
                            .set(MoveStorageDetail::getFromRepoId, fromLocation.getRepositoryId())
                            .set(MoveStorageDetail::getToRepoId, toLocation.getRepositoryId())
                            .set(MoveStorageDetail::getFromLogicRepoId, fromLocation.getLogicRepositoryId())
                            .set(MoveStorageDetail::getToLogicRepoId, toLocation.getRepositoryId())
                            .set(MoveStorageDetail::getUpdateAt, now)
            );
        }
        this.baseMapper.update(
                new LambdaUpdateWrapper<MoveStorage>()
                        .eq(MoveStorage::getId, moveStorage.getId())
                        .set(MoveStorage::getStatus, 2)
                        .set(MoveStorage::getUpdateAt, now)
        );
    }

    @Override
    public void startMoveStorage(MoveStorage moveStorage) {
        Integer moveStorageId = moveStorage.getId();
        MoveStorage realMoveStorage = this.baseMapper.selectById(moveStorageId);
        Integer status = realMoveStorage.getStatus();
        if (status != 2) {
            throw new BusinessException(ErrorCode.FAIL, "只有锁定状态的移位单才可以执行移位操作");
        }
        this.loadMoveStorageDetails(realMoveStorage);
        LocalDateTime now = LocalDateTime.now();

        for (MoveStorageDetail detail : realMoveStorage.getDetails()) {
            Integer fromStorageLocationId = detail.getFromStorageLocationId();
            Integer toStorageLocationId = detail.getToStorageLocationId();
            String sku = detail.getSku();
            Integer moveCount = detail.getMoveCount();
            LocationStorage fromLocation = this.locationStorageService.getByLocationAndSku(fromStorageLocationId, sku);
            LocationStorage toLocation = this.locationStorageService.getByLocationAndSku(toStorageLocationId, sku);
            Integer availableCount = fromLocation.getAvailableCount();
            if (moveCount > availableCount) {
                throw new BusinessException(ErrorCode.FAIL, "移出库位库存不足");
            }

            this.locationStorageService.removeStorage(fromStorageLocationId, sku, moveCount, moveStorageId, moveStorage.getMoveStorageCode(), 3, detail.getId());
            this.locationStorageService.removeStorage(toStorageLocationId, sku, -moveCount, moveStorageId, moveStorage.getMoveStorageCode(), 3, detail.getId());
        }
        this.baseMapper.update(
                new LambdaUpdateWrapper<MoveStorage>()
                        .eq(MoveStorage::getId, moveStorage.getId())
                        .set(MoveStorage::getStatus, 3)
                        .set(MoveStorage::getUpdateAt, now)
        );
    }

    @Override
    public void cancelMoveStorage(MoveStorage moveStorage) {
        Integer moveStorageId = moveStorage.getId();
        MoveStorage realMoveStorage = this.baseMapper.selectById(moveStorageId);
        this.loadMoveStorageDetails(realMoveStorage);
        Integer status = realMoveStorage.getStatus();
        if (status == 2) {
            this.baseMapper.deleteById(moveStorageId);
        } else if (status == 3) {
            LocalDateTime now = LocalDateTime.now();

            for (MoveStorageDetail detail : realMoveStorage.getDetails()) {
                Integer fromStorageLocationId = detail.getFromStorageLocationId();
                Integer toStorageLocationId = detail.getToStorageLocationId();
                String sku = detail.getSku();
                Integer moveCount = detail.getMoveCount();
                LocationStorage fromLocation = this.locationStorageService.getByLocationAndSku(fromStorageLocationId, sku);
                LocationStorage toLocation = this.locationStorageService.getByLocationAndSku(toStorageLocationId, sku);
                Integer availableCount = fromLocation.getAvailableCount();

//            Integer storageLocationId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId
                this.locationStorageService.updateUnlockCount(fromLocation.getStorageLocationId(), sku, moveCount, moveStorageId, moveStorage.getMoveStorageCode(), 3, detail.getId());
            }
            this.baseMapper.update(
                    new LambdaUpdateWrapper<MoveStorage>()
                            .eq(MoveStorage::getId, moveStorage.getId())
                            .set(MoveStorage::getStatus, 4)
                            .set(MoveStorage::getUpdateAt, now)
            );
        } else {
            throw new BusinessException(ErrorCode.FAIL, "移位单已取消或者已执行完成");
        }
    }
}
