package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.entity.OperationLog;
import com.shendu.wms.mapper.OperationLogMapper;
import com.shendu.wms.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作日志服务实现类
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    /**
     * 保存操作日志，使用REQUIRES_NEW确保日志记录不受业务事务影响
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveOperationLog(OperationLog log) {
        operationLogMapper.insert(log);
    }

    /**
     * 分页查询操作日志
     */
    @Override
    public IPage<OperationLog> queryLogPage(
            Page<OperationLog> page,
            String module,
            String operationType,
            String operatorName,
            String result,
            String startTime,
            String endTime
    ) {
        return operationLogMapper.selectLogPage(page, module, operationType, operatorName, result, startTime, endTime);
    }
}
