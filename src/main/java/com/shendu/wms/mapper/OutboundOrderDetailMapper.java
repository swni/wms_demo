package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.OutboundOrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 出库单明细表Mapper接口
 */
@Mapper
public interface OutboundOrderDetailMapper extends BaseMapper<OutboundOrderDetail> {

    /**
     * 根据出库单ID查询明细
     */
    List<OutboundOrderDetail> selectByOrderId(@Param("orderId") Integer orderId);

    /**
     * 根据逻辑仓库ID和SKU查询明细
     */
    List<OutboundOrderDetail> selectByLogicRepoAndSku(
            @Param("logicRepositoryId") Integer logicRepositoryId,
            @Param("sku") String sku);

    /**
     * 批量插入明细
     */
    int batchInsert(@Param("details") List<OutboundOrderDetail> details);
}
