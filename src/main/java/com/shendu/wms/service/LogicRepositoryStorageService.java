package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.LogicRepositoryStorage;
import com.shendu.wms.model.OutboundStorageResult;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface LogicRepositoryStorageService extends IService<LogicRepositoryStorage> {

    /**
     * 分页查询逻辑仓库存
     */
    IPage<LogicRepositoryStorage> selectPage(Page<LogicRepositoryStorage> page, LogicRepositoryStorage queryEntity);

    /**
     * 根据逻辑仓库ID查询库存列表
     */
    List<LogicRepositoryStorage> getByLogicRepositoryId(Integer logicRepositoryId);

    /**
     * 根据逻辑仓库ID和SKU查询库存
     */
    LogicRepositoryStorage getByLogicRepoAndSku(Integer logicRepositoryId, String sku);

    /**
     * 新增逻辑仓库存记录
     */
    boolean saveLogicRepositoryStorage(LogicRepositoryStorage storage);

    /**
     * 更新库存数量（用于入库、出库等操作）
     * @param logicRepositoryId 逻辑仓库ID
     * @param sku 商品SKU
     * @param productCountChange 库存变动数量（正数增加，负数减少）
     * @param lockedCountChange 锁定数量变动（正数增加，负数减少）
     * @return 是否更新成功
     */
    boolean updateStock(Integer logicRepositoryId, String sku, int productCountChange, int lockedCountChange);

    //无论预占，预配，逻辑仓货物不够，直接返回缺货
    //货够，预占直接锁定逻辑仓，实体仓库存，不处理库位库存
    //预配，按顺序锁定库位库存，然后锁定逻辑仓，实体仓库存
    OutboundStorageResult updateStorage(Integer logicRepositoryId, String sku, int productCountChange, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);

    /**
     * 批量更新库存（用于移位等操作）
     */
    boolean batchUpdateStock(List<LogicRepositoryStorage> storageList);

    /**
     * 删除逻辑仓库存记录
     */
    boolean removeLogicRepositoryStorageById(Integer id);

    void updateUnlockCount(Integer logicRepositoryId, String sku, int unlockCount, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);

    void removeStorage(Integer logicRepositoryId, String sku, int count, Integer orderId, String orderCode, Integer orderType, Integer orderDetailId);
}
