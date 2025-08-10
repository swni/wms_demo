package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.entity.Logging;
import com.shendu.wms.mapper.LoggingMapper;
import com.shendu.wms.service.LoggingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存变动日志Service实现类
 */
@Service
public class LoggingServiceImpl extends ServiceImpl<LoggingMapper, Logging> implements LoggingService {

    private final LoggingMapper loggingMapper;

    public LoggingServiceImpl(LoggingMapper loggingMapper) {
        this.loggingMapper = loggingMapper;
    }

//    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean createLog(Logging log) {
        // 设置时间戳
        LocalDateTime now = LocalDateTime.now();
        log.setCreateAt(now);
        log.setUpdateAt(now);
        return loggingMapper.insert(log) > 0;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public boolean batchCreateLogs(List<Logging> logs) {
        if (logs == null || logs.isEmpty()) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();
        // 为所有日志设置时间戳
        logs.forEach(log -> {
            log.setCreateAt(now);
            log.setUpdateAt(now);
            // 确保result有默认值
            if (log.getResult() == null) {
                log.setResult(1);
            }
        });

        return loggingMapper.batchInsert(logs) > 0;
    }

    @Override
    public IPage<Logging> queryPage(Page<Logging> page,
                                    String orderCode,
                                    Integer orderType,
                                    Integer repositoryId,
                                    Integer logicRepositoryId,
                                    String sku,
                                    Integer result,
                                    LocalDateTime startTime,
                                    LocalDateTime endTime) {
        return loggingMapper.selectPage(page, orderCode, orderType, repositoryId,
                logicRepositoryId, sku, result, startTime, endTime);
    }

    @Override
    public List<Logging> getByOrder(String orderCode, Integer orderType) {
        return loggingMapper.selectByOrder(orderCode, orderType);
    }

    @Override
    public List<Logging> getBySku(String sku, Integer repositoryId) {
        return loggingMapper.selectBySku(sku, repositoryId);
    }
}
