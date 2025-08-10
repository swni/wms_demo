package com.shendu.wms.mapper;

import com.shendu.wms.entity.PickingLocationGuide;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 配货指引Mapper接口
 */
@Mapper
public interface PickingGuideMapper {

    /**
     * 根据出库单ID查询配货库位指引，按拣货顺序排序
     *
     * @param outboundOrderId 出库单ID
     * @param includeAllocated 是否包含预分配记录
     * @param includeOccupied 是否包含预占记录
     * @return 配货库位指引列表
     */
    List<PickingLocationGuide> selectPickingLocations(
            @Param("outboundOrderId") Integer outboundOrderId,
            @Param("includeAllocated") boolean includeAllocated,
            @Param("includeOccupied") boolean includeOccupied);

    /**
     * 根据出库单ID和拣货序号查询特定库位指引
     *
     * @param outboundOrderId 出库单ID
     * @param sequence 拣货序号
     * @return 库位指引信息
     */
    PickingLocationGuide selectBySequence(
            @Param("outboundOrderId") Integer outboundOrderId,
            @Param("sequence") Integer sequence);

    /**
     * 查询指定出库单的最大拣货序号
     *
     * @param outboundOrderId 出库单ID
     * @return 最大拣货序号
     */
    Integer selectMaxSequence(@Param("outboundOrderId") Integer outboundOrderId);
}
