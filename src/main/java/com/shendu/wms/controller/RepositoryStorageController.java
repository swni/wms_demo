package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.RepositoryStorage;
import com.shendu.wms.service.RepositoryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/repository-storage")
//@Api(tags = "物理仓库存管理")
public class RepositoryStorageController {

    @Autowired
    private RepositoryStorageService repositoryStorageService;

    //@ApiOperation("分页查询物理仓库存")
    @GetMapping("/page")
    public Result<IPage<RepositoryStorage>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            RepositoryStorage queryEntity) {
        Page<RepositoryStorage> page = new Page<>(pageNum, pageSize);
        return Result.success(repositoryStorageService.selectPage(page, queryEntity));
    }

    //@ApiOperation("根据物理仓库ID查询库存列表")
    @GetMapping("/by-repo/{repoId}")
    public Result<List<RepositoryStorage>> getByRepoId(@PathVariable Integer repoId) {
        return Result.success(repositoryStorageService.getByRepositoryId(repoId));
    }

    //@ApiOperation("根据物理仓库ID和SKU查询库存")
    @GetMapping("/by-repo-sku")
    public Result<RepositoryStorage> getByRepoAndSku(
            @RequestParam Integer repoId,
            @RequestParam String sku) {
        return Result.success(repositoryStorageService.getByRepoAndSku(repoId, sku));
    }

    //@ApiOperation("新增物理仓库存记录")
    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody RepositoryStorage storage) {
        return Result.success(repositoryStorageService.saveRepositoryStorage(storage));
    }

    //@ApiOperation("更新库存数量")
    @PostMapping("/update-stock")
    public Result<Boolean> updateStock(
            @RequestParam Integer repoId,
            @RequestParam String sku,
            @RequestParam int productCountChange,
            @RequestParam int lockedCountChange) {
        return Result.success(repositoryStorageService.updateStock(
                repoId, sku, productCountChange, lockedCountChange));
    }

    //@ApiOperation("批量更新库存")
    @PostMapping("/batch-update")
    public Result<Boolean> batchUpdate(@Valid @RequestBody List<RepositoryStorage> storageList) {
        return Result.success(repositoryStorageService.batchUpdateStock(storageList));
    }

    //@ApiOperation("更新库存记录")
    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody RepositoryStorage storage) {
        return Result.success(repositoryStorageService.updateById(storage));
    }

    //@ApiOperation("删除库存记录")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Integer id) {
        return Result.success(repositoryStorageService.removeRepositoryStorageById(id));
    }
}
