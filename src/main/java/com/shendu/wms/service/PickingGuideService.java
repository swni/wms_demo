package com.shendu.wms.service;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.PickingLocationGuide;

import java.util.List;

/**
 * 配货指引Service接口
 */
public interface PickingGuideService {

    /**
     * 根据出库单ID查询配货库位指引列表
     *
     * @param outboundOrderId 出库单ID
     * @param includeAllocated 是否包含预分配记录
     * @param includeOccupied 是否包含预占记录
     * @return 配货库位指引列表
     */
    Result<List<PickingLocationGuide>> getPickingLocations(
            Integer outboundOrderId, boolean includeAllocated, boolean includeOccupied);

    /**
     * 根据出库单ID和拣货序号查询特定库位指引
     *
     * @param outboundOrderId 出库单ID
     * @param sequence 拣货序号
     * @return 库位指引信息
     */
    Result<PickingLocationGuide> getBySequence(Integer outboundOrderId, Integer sequence);

    /**
     * 获取下一个拣货序号的库位指引
     *
     * @param outboundOrderId 出库单ID
     * @return 下一个库位指引信息
     */
    Result<PickingLocationGuide> getNextSequence(Integer outboundOrderId);

    /**
     * 获取上一个拣货序号的库位指引
     *
     * @param outboundOrderId 出库单ID
     * @param currentSequence 当前拣货序号
     * @return 上一个库位指引信息
     */
    Result<PickingLocationGuide> getPrevSequence(Integer outboundOrderId, Integer currentSequence);
}
