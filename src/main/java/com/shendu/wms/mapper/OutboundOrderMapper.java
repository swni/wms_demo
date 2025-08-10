package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.OutboundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 出库单Mapper接口
 */
@Mapper
public interface OutboundOrderMapper extends BaseMapper<OutboundOrder> {

    /**
     * 根据订单号查询出库单
     */
    OutboundOrder selectByOrderCode(@Param("orderCode") String orderCode);

    /**
     * 根据仓库ID和状态查询出库单
     */
    List<OutboundOrder> selectByRepositoryAndStatus(
            @Param("repositoryId") Integer repositoryId,
            @Param("status") Integer status);
}
