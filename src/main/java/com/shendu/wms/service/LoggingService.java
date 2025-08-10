package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.Logging;

import java.time.LocalDateTime;
import java.util.List;

public interface LoggingService {
    boolean createLog(Logging log);

    boolean batchCreateLogs(List<Logging> logs);

    IPage<Logging> queryPage(Page<Logging> page,
                             String orderCode,
                             Integer orderType,
                             Integer repositoryId,
                             Integer logicRepositoryId,
                             String sku,
                             Integer result,
                             LocalDateTime startTime,
                             LocalDateTime endTime);

    List<Logging> getByOrder(String orderCode, Integer orderType);

    List<Logging> getBySku(String sku, Integer repositoryId);
}
