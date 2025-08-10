package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.RepositoryStorage;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface RepositoryStorageService extends IService<RepositoryStorage> {

    /**
     * 分页查询物理仓库存
     */
    IPage<RepositoryStorage> selectPage(Page<RepositoryStorage> page, RepositoryStorage queryEntity);

    /**
     * 根据物理仓库ID查询库存列表
     */
    List<RepositoryStorage> getByRepositoryId(Integer repositoryId);

    /**
     * 根据物理仓库ID和SKU查询库存
     */
    RepositoryStorage getByRepoAndSku(Integer repositoryId, String sku);

    /**
     * 新增物理仓库存记录
     */
    boolean saveRepositoryStorage(RepositoryStorage storage);

    /**
     * 更新库存数量（用于入库、出库等操作）
     * @param repositoryId 物理仓库ID
     * @param sku 商品SKU
     * @param productCountChange 库存变动数量（正数增加，负数减少）
     * @param lockedCountChange 锁定数量变动（正数增加，负数减少）
     * @return 是否更新成功
     */
    boolean updateStock(Integer repositoryId, String sku, int productCountChange, int lockedCountChange);

    /**
     * 批量更新库存
     */
    boolean batchUpdateStock(List<RepositoryStorage> storageList);

    /**
     * 删除物理仓库存记录
     */
    boolean removeRepositoryStorageById(Integer id);

    void updateLockedCount(Integer repositoryId, String sku, int productCountChange, String orderCode, Integer orderType);

    void updateUnlockCount(Integer repositoryId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);

    void removeStorage(Integer repositoryId, String sku, int count, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);
}
