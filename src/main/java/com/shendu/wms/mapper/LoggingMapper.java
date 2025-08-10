package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.Logging;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存变动日志Mapper接口
 */
@Mapper
public interface LoggingMapper extends BaseMapper<Logging> {

    /**
     * 分页查询库存变动日志
     */
    IPage<Logging> selectPage(Page<Logging> page,
                              @Param("orderCode") String orderCode,
                              @Param("orderType") Integer orderType,
                              @Param("repositoryId") Integer repositoryId,
                              @Param("logicRepositoryId") Integer logicRepositoryId,
                              @Param("sku") String sku,
                              @Param("result") Integer result,
                              @Param("startTime") LocalDateTime startTime,
                              @Param("endTime") LocalDateTime endTime);

    /**
     * 根据订单编号和类型查询日志
     */
    List<Logging> selectByOrder(@Param("orderCode") String orderCode,
                                @Param("orderType") Integer orderType);

    /**
     * 根据SKU查询库存变动记录
     */
    List<Logging> selectBySku(@Param("sku") String sku,
                              @Param("repositoryId") Integer repositoryId);

    /**
     * 批量插入库存日志
     */
    int batchInsert(@Param("list") List<Logging> loggingList);
}
