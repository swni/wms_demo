package com.shendu.wms.controller;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.MoveStorage;
import com.shendu.wms.service.MoveStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 移位单Controller
 */
@RestController
@RequestMapping("/api/move-storage")
public class MoveStorageController {

    @Autowired
    private MoveStorageService moveStorageService;

    /**
     * 获取所有移位单（包含明细）
     */
    @GetMapping
    public Result<List<MoveStorage>> getAllMoveStorages() {
        return moveStorageService.getAllMoveStorages();
    }

    /**
     * 根据ID获取移位单（包含明细）
     */
    @GetMapping("/{id}")
    public Result<MoveStorage> getMoveStorageById(@PathVariable Integer id) {
        return moveStorageService.getMoveStorageById(id);
    }

    /**
     * 根据单号获取移位单（包含明细）
     */
    @GetMapping("/code/{code}")
    public Result<MoveStorage> getMoveStorageByCode(@PathVariable String code) {
        return moveStorageService.getMoveStorageByCode(code);
    }

    /**
     * 根据仓库ID和状态获取移位单
     */
    @GetMapping("/repository/{repositoryId}/status/{status}")
    public Result<List<MoveStorage>> getMoveStoragesByRepositoryAndStatus(
            @PathVariable Integer repositoryId,
            @PathVariable Integer status) {
        return moveStorageService.getMoveStoragesByRepositoryAndStatus(repositoryId, status);
    }

    /**
     * 创建移位单（可包含明细）
     * 请求体示例:
     * {
     *   "repositoryId": 1,
     *   "status": 1,
     *   "details": [
     *     {
     *       "fromLogicRepoId": 1,
     *       "toLogicRepoId": 2,
     *       "fromStorageLocationId": 1,
     *       "toStorageLocationId": 2,
     *       "sku": "PROD001#500ml/瓶",
     *       "moveCount": 10
     *     }
     *   ]
     * }
     */
    @PostMapping
    public Result<MoveStorage> createMoveStorage(@RequestBody MoveStorage moveStorage) {
        return moveStorageService.createMoveStorage(moveStorage);
    }

    /**
     * 更新移位单（可同时更新明细）
     */
    @PutMapping
    public Result<MoveStorage> updateMoveStorage(@RequestBody MoveStorage moveStorage) {
        return moveStorageService.updateMoveStorage(moveStorage);
    }

    /**
     * 更新移位单状态
     * 状态说明：1-待执行，2-已完成，3-已取消
     */
    @PutMapping("/{id}/status")
    public Result<MoveStorage> updateStatus(
            @PathVariable Integer id,
            @RequestParam Integer status) {
        return moveStorageService.updateStatus(id, status);
    }

    /**
     * 删除移位单（同时删除关联的明细）
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteMoveStorage(@PathVariable Integer id) {
        return moveStorageService.deleteMoveStorage(id);
    }

    /**
     * 获取移位单及其明细
     */
    @GetMapping("/{id}/with-details")
    public Result<Map<String, Object>> getMoveStorageWithDetails(@PathVariable Integer id) {
        return moveStorageService.getMoveStorageWithDetails(id);
    }
}
