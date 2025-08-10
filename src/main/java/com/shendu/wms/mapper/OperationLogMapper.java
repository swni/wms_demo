package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 分页查询操作日志，支持多条件筛选
     */
    IPage<OperationLog> selectLogPage(
            Page<OperationLog> page,
            @Param("module") String module,
            @Param("operationType") String operationType,
            @Param("operatorName") String operatorName,
            @Param("result") String result,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime
    );
}
