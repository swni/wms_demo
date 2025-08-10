package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.LogicRepositoryStorage;
import com.shendu.wms.service.LogicRepositoryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/logic-repository-storage")
//@Api(tags = "逻辑仓库存管理")
public class LogicRepositoryStorageController {

    @Autowired
    private LogicRepositoryStorageService logicRepositoryStorageService;

    //@ApiOperation("分页查询逻辑仓库存")
    @GetMapping("/page")
    public Result<IPage<LogicRepositoryStorage>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            LogicRepositoryStorage queryEntity) {
        Page<LogicRepositoryStorage> page = new Page<>(pageNum, pageSize);
        return Result.success(logicRepositoryStorageService.selectPage(page, queryEntity));
    }

    //@ApiOperation("根据逻辑仓库ID查询库存列表")
    @GetMapping("/by-logic-repo/{logicRepoId}")
    public Result<List<LogicRepositoryStorage>> getByLogicRepoId(@PathVariable Integer logicRepoId) {
        return Result.success(logicRepositoryStorageService.getByLogicRepositoryId(logicRepoId));
    }

    //@ApiOperation("根据逻辑仓库ID和SKU查询库存")
    @GetMapping("/by-logic-repo-sku")
    public Result<LogicRepositoryStorage> getByLogicRepoAndSku(
            @RequestParam Integer logicRepoId,
            @RequestParam String sku) {
        return Result.success(logicRepositoryStorageService.getByLogicRepoAndSku(logicRepoId, sku));
    }

    //@ApiOperation("新增逻辑仓库存记录")
    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody LogicRepositoryStorage storage) {
        return Result.success(logicRepositoryStorageService.saveLogicRepositoryStorage(storage));
    }

    //@ApiOperation("更新库存数量")
    @PostMapping("/update-stock")
    public Result<Boolean> updateStock(
            @RequestParam Integer logicRepoId,
            @RequestParam String sku,
            @RequestParam int productCountChange,
            @RequestParam int lockedCountChange) {
        return Result.success(logicRepositoryStorageService.updateStock(
                logicRepoId, sku, productCountChange, lockedCountChange));
    }

    //@ApiOperation("批量更新库存")
    @PostMapping("/batch-update")
    public Result<Boolean> batchUpdate(@Valid @RequestBody List<LogicRepositoryStorage> storageList) {
        return Result.success(logicRepositoryStorageService.batchUpdateStock(storageList));
    }

    //@ApiOperation("更新库存记录")
    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody LogicRepositoryStorage storage) {
        return Result.success(logicRepositoryStorageService.updateById(storage));
    }

    //@ApiOperation("删除库存记录")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Integer id) {
        return Result.success(logicRepositoryStorageService.removeLogicRepositoryStorageById(id));
    }
}
