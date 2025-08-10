package com.shendu.wms.controller;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.PickingLocationGuide;
import com.shendu.wms.service.PickingGuideService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 配货指引Controller
 * 提供配货库位查询接口，支持按拣货顺序排序和指引
 */
@RestController
@RequestMapping("/api/picking-guide")
public class PickingGuideController {

    private final PickingGuideService pickingGuideService;

    public PickingGuideController(PickingGuideService pickingGuideService) {
        this.pickingGuideService = pickingGuideService;
    }

    /**
     * 查询指定出库单的所有配货库位指引
     *
     * @param outboundOrderId 出库单ID
     * @param includeAllocated 是否包含预分配记录（默认true）
     * @param includeOccupied 是否包含预占记录（默认true）
     * @return 配货库位指引列表
     */
    @GetMapping
    public Result<List<PickingLocationGuide>> getPickingLocations(
            @RequestParam Integer outboundOrderId,
            @RequestParam(defaultValue = "true") boolean includeAllocated,
            @RequestParam(defaultValue = "true") boolean includeOccupied) {

        return pickingGuideService.getPickingLocations(outboundOrderId, includeAllocated, includeOccupied);
    }

    /**
     * 根据拣货序号查询特定库位指引
     *
     * @param outboundOrderId 出库单ID
     * @param sequence 拣货序号
     * @return 库位指引信息
     */
    @GetMapping("/sequence")
    public Result<PickingLocationGuide> getBySequence(
            @RequestParam Integer outboundOrderId,
            @RequestParam Integer sequence) {

        return pickingGuideService.getBySequence(outboundOrderId, sequence);
    }

    /**
     * 获取下一个拣货序号的库位指引
     *
     * @param outboundOrderId 出库单ID
     * @return 下一个库位指引信息
     */
    @GetMapping("/next")
    public Result<PickingLocationGuide> getNextSequence(
            @RequestParam Integer outboundOrderId) {

        return pickingGuideService.getNextSequence(outboundOrderId);
    }

    /**
     * 获取上一个拣货序号的库位指引
     *
     * @param outboundOrderId 出库单ID
     * @param currentSequence 当前拣货序号
     * @return 上一个库位指引信息
     */
    @GetMapping("/prev")
    public Result<PickingLocationGuide> getPrevSequence(
            @RequestParam Integer outboundOrderId,
            @RequestParam Integer currentSequence) {

        return pickingGuideService.getPrevSequence(outboundOrderId, currentSequence);
    }
}
