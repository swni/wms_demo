package com.shendu.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.MoveStorage;
import com.shendu.wms.entity.MoveStorageDetail;

import java.util.List;
import java.util.Map;

/**
 * 移位单Service接口
 */
public interface MoveStorageService extends IService<MoveStorage> {

    /**
     * 获取所有移位单（包含明细）
     */
    Result<List<MoveStorage>> getAllMoveStorages();

    /**
     * 根据ID获取移位单（包含明细）
     */
    Result<MoveStorage> getMoveStorageById(Integer id);

    /**
     * 根据单号获取移位单（包含明细）
     */
    Result<MoveStorage> getMoveStorageByCode(String code);

    /**
     * 根据仓库ID和状态获取移位单
     */
    Result<List<MoveStorage>> getMoveStoragesByRepositoryAndStatus(Integer repositoryId, Integer status);

    /**
     * 创建移位单（包含明细）
     */
    Result<MoveStorage> createMoveStorage(MoveStorage moveStorage);

    /**
     * 更新移位单
     */
    Result<MoveStorage> updateMoveStorage(MoveStorage moveStorage);

    /**
     * 更新移位单状态
     */
    Result<MoveStorage> updateStatus(Integer id, Integer status);

    /**
     * 删除移位单
     */
    Result<Boolean> deleteMoveStorage(Integer id);

    /**
     * 获取移位单及其明细
     */
    Result<Map<String, Object>> getMoveStorageWithDetails(Integer id);

    void lockMoveStorage(MoveStorage moveStorage);

    void startMoveStorage(MoveStorage moveStorage);

    void cancelMoveStorage(MoveStorage moveStorage);
}
