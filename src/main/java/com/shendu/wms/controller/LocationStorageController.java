package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.LocationStorage;
import com.shendu.wms.model.bo.OutboundBO;
import com.shendu.wms.service.LocationStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/location-storage")
//@Api(tags = "库位库存管理")
public class LocationStorageController {

    @Autowired
    private LocationStorageService locationStorageService;

//    @ApiOperation("分页查询库位库存")
    @GetMapping("/page")
    public Result<IPage<LocationStorage>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            LocationStorage queryEntity) {
        Page<LocationStorage> page = new Page<>(pageNum, pageSize);
        return Result.success(locationStorageService.selectPage(page, queryEntity));
    }

//    @ApiOperation("根据库位ID查询库存列表")
    @GetMapping("/by-location/{locationId}")
    public Result<List<LocationStorage>> getByLocationId(@PathVariable Integer locationId) {
        return Result.success(locationStorageService.getByStorageLocationId(locationId));
    }

//    @ApiOperation("根据逻辑仓库ID查询库存列表")
    @GetMapping("/by-logic-repo/{logicRepoId}")
    public Result<List<LocationStorage>> getByLogicRepoId(@PathVariable Integer logicRepoId) {
        return Result.success(locationStorageService.getByLogicRepositoryId(logicRepoId));
    }

//    @ApiOperation("根据库位ID和SKU查询库存")
    @GetMapping("/by-location-sku")
    public Result<LocationStorage> getByLocationAndSku(
            @RequestParam Integer locationId,
            @RequestParam String sku) {
        return Result.success(locationStorageService.getByLocationAndSku(locationId, sku));
    }

//    @ApiOperation("新增库位库存记录")
    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody LocationStorage storage) {
        return Result.success(locationStorageService.saveLocationStorage(storage));
    }

//    @ApiOperation("更新库存数量")
    @PostMapping("/update-stock")
    public Result<Boolean> updateStock(
            @RequestParam Integer locationId,
            @RequestParam String sku,
            @RequestParam int productCountChange,
            @RequestParam int lockedCountChange) {
        return Result.success(locationStorageService.updateStock(
                locationId, sku, productCountChange, lockedCountChange));
    }

//    @ApiOperation("批量更新库存")
    @PostMapping("/batch-update")
    public Result<Boolean> batchUpdate(@Valid @RequestBody List<LocationStorage> storageList) {
        return Result.success(locationStorageService.batchUpdateStock(storageList));
    }

//    @ApiOperation("更新库存记录")
    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody LocationStorage storage) {
        return Result.success(locationStorageService.updateById(storage));
    }

//    @ApiOperation("删除库存记录")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Integer id) {
        return Result.success(locationStorageService.removeLocationStorageById(id));
    }

    @PostMapping("/outbound")
    public Result<Boolean> outbound(@RequestBody OutboundBO outboundBO) {
        this.locationStorageService.removeStorage(
                outboundBO.getStorageLocationId(),
                outboundBO.getSku(),
                outboundBO.getCount(),
                outboundBO.getOrderId(),
                outboundBO.getOrderCode(),
                outboundBO.getOrderType(),
                outboundBO.getOrderDetailId()
        );
        return Result.success();
    }
}
