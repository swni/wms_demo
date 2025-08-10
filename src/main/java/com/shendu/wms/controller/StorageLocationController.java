package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.Result;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.StorageLocation;
import com.shendu.wms.service.StorageLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/storage-locations")
//@Api(tags = "库位管理")
public class StorageLocationController {

    @Autowired
    private StorageLocationService storageLocationService;

    @GetMapping("/{id}")
    //@ApiOperation("根据ID获取库位信息")
    public Result<StorageLocation> getStorageLocationById(
            @PathVariable Long id) {
        StorageLocation storageLocation = storageLocationService.getById(id);
        if (storageLocation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "库位不存在");
        }
        return Result.success(storageLocation);
    }

    @GetMapping("/repository/{repositoryId}")
    //@ApiOperation("根据物理仓库ID获取所有库位")
    public Result<List<StorageLocation>> getByRepositoryId(
            @PathVariable Integer repositoryId) {
        List<StorageLocation> storageLocations = storageLocationService.findByRepositoryId(repositoryId);
        return Result.success(storageLocations);
    }

    @GetMapping("/logic-repository/{logicRepositoryId}")
    //@ApiOperation("根据逻辑仓库ID获取所有库位")
    public Result<List<StorageLocation>> getByLogicRepositoryId(
            @PathVariable Integer logicRepositoryId) {
        List<StorageLocation> storageLocations = storageLocationService.findByLogicRepositoryId(logicRepositoryId);
        return Result.success(storageLocations);
    }

    @GetMapping
    //@ApiOperation("分页查询库位列表")
    public Result<IPage<StorageLocation>> getStorageLocationPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer repositoryId,
            @RequestParam(required = false) Integer logicRepositoryId,
            @RequestParam(required = false) String storageLocationCode,
            @RequestParam(required = false) String storageLocationName) {

        Page<StorageLocation> page = new Page<>(pageNum, pageSize);
        IPage<StorageLocation> storageLocationPage = storageLocationService.findPage(
                page, repositoryId, logicRepositoryId, storageLocationCode, storageLocationName);
        return Result.success(storageLocationPage);
    }

    @PostMapping
    //@ApiOperation("创建新库位")
    public Result<StorageLocation> createStorageLocation(
            @Validated @RequestBody StorageLocation storageLocation) {
        return Result.success(storageLocationService.createStorageLocation(storageLocation));
    }

    @PutMapping
    //@ApiOperation("更新库位信息")
    public Result<StorageLocation> updateStorageLocation(
            @Validated @RequestBody StorageLocation storageLocation) {
        return Result.success(storageLocationService.updateStorageLocation(storageLocation));
    }

    @DeleteMapping("/{ids}")
    //@ApiOperation("删除库位")
    public Result<?> deleteStorageLocation(
            @PathVariable List<Integer> ids) {
        storageLocationService.deleteStorageLocation(ids);
        return Result.success();
    }
}

