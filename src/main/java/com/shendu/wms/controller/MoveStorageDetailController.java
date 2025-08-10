package com.shendu.wms.controller;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.MoveStorageDetail;
import com.shendu.wms.service.MoveStorageDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 移位单明细Controller
 */
@RestController
@RequestMapping("/api/move-storage-detail")
public class MoveStorageDetailController {

    @Autowired
    private MoveStorageDetailService moveStorageDetailService;

    /**
     * 根据移位单ID获取明细列表
     */
    @GetMapping("/move-storage/{moveStorageId}")
    public Result<List<MoveStorageDetail>> getDetailsByMoveStorageId(@PathVariable Integer moveStorageId) {
        return moveStorageDetailService.getDetailsByMoveStorageId(moveStorageId);
    }

    /**
     * 添加移位单明细
     */
    @PostMapping
    public Result<MoveStorageDetail> addDetail(@RequestBody MoveStorageDetail detail) {
        return moveStorageDetailService.addDetail(detail);
    }

    /**
     * 批量添加移位单明细
     */
    @PostMapping("/batch")
    public Result<Boolean> batchAddDetails(@RequestBody List<MoveStorageDetail> details) {
        return moveStorageDetailService.batchAddDetails(details);
    }

    /**
     * 更新移位单明细
     */
    @PutMapping
    public Result<MoveStorageDetail> updateDetail(@RequestBody MoveStorageDetail detail) {
        return moveStorageDetailService.updateDetail(detail);
    }

    /**
     * 删除移位单明细
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteDetail(@PathVariable Integer id) {
        return moveStorageDetailService.deleteDetail(id);
    }
}
