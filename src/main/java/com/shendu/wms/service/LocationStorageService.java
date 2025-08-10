package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.LocationStorage;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface LocationStorageService extends IService<LocationStorage> {

    /**
     * 分页查询库位库存
     */
    IPage<LocationStorage> selectPage(Page<LocationStorage> page, LocationStorage queryEntity);

    /**
     * 根据库位ID查询库存列表
     */
    List<LocationStorage> getByStorageLocationId(Integer storageLocationId);

    /**
     * 根据逻辑仓库ID查询库存列表
     */
    List<LocationStorage> getByLogicRepositoryId(Integer logicRepositoryId);

    /**
     * 根据库位ID和SKU查询库存
     */
    LocationStorage getByLocationAndSku(Integer storageLocationId, String sku);

    /**
     * 新增库位库存记录
     */
    boolean saveLocationStorage(LocationStorage storage);

    /**
     * 更新库存数量（用于入库、出库等操作）
     * @param storageLocationId 库位ID
     * @param sku 商品SKU
     * @param productCountChange 库存变动数量（正数增加，负数减少）
     * @param lockedCountChange 锁定数量变动（正数增加，负数减少）
     * @return 是否更新成功
     */
    boolean updateStock(Integer storageLocationId, String sku, int productCountChange, int lockedCountChange);

    /**
     * 批量更新库存（用于移位等操作）
     */
    boolean batchUpdateStock(List<LocationStorage> storageList);

    /**
     * 删除库位库存记录
     */
    boolean removeLocationStorageById(Integer id);

    void updateLockedCount(LocationStorage locationStorage, int productCountChange, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);

    void updateUnlockCount(Integer storageLocationId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);

    void removeStorage(Integer storageLocationId, String sku, int count, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);
}
