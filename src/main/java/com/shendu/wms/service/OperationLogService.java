package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.OperationLog;

/**
 * 操作日志服务接口
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 保存操作日志
     */
    void saveOperationLog(OperationLog log);

    /**
     * 分页查询操作日志
     */
    IPage<OperationLog> queryLogPage(
            Page<OperationLog> page,
            String module,
            String operationType,
            String operatorName,
            String result,
            String startTime,
            String endTime
    );
}
