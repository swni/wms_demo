package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.SysOperationLog;
import com.shendu.wms.mapper.SysOperationLogMapper;
import com.shendu.wms.service.SysOperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 系统操作日志服务实现类
 * 实现日志记录和查询的业务逻辑
 */
@Service
@RequiredArgsConstructor
public class SysOperationLogServiceImpl implements SysOperationLogService {

    private final SysOperationLogMapper sysOperationLogMapper;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 记录系统操作日志
     * 使用REQUIRES_NEW传播级别确保日志独立记录
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordLog(Integer operatorId,
                          String operatorName,
                          String module,
                          String operationType,
                          String description,
                          String requestParams,
                          String beforeData,
                          String afterData,
                          String result,
                          String errorMsg) {
        SysOperationLog log = new SysOperationLog();
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setModule(module);
        log.setOperationType(operationType == null?"ADD":operationType);
        log.setDescription(description);
        log.setOperationTime(LocalDateTime.now());
        log.setResult(result == null ? "SUCCESS" : result);
        log.setErrorMsg(errorMsg);

        // 设置可选参数
        if (StringUtils.hasText(requestParams)) {
            log.setRequestParams(requestParams);
        }
        if (StringUtils.hasText(beforeData)) {
            log.setBeforeData(beforeData);
        }
        if (StringUtils.hasText(afterData)) {
            log.setAfterData(afterData);
        }

        sysOperationLogMapper.insert(log);
    }

    /**
     * 分页查询系统操作日志
     */
    @Override
    public IPage<SysOperationLog> queryLogPage(Page<SysOperationLog> page,
                                               String module,
                                               Integer operatorId,
                                               LocalDateTime startTime,
                                               LocalDateTime endTime) {
        // 转换时间格式为字符串
        String start = startTime != null ? startTime.format(formatter) : null;
        String end = endTime != null ? endTime.format(formatter) : null;

        return sysOperationLogMapper.selectPage(page, module, operatorId, start, end);
    }

    /**
     * 根据ID查询日志详情
     */
    @Override
    public SysOperationLog getLogDetail(Long id) {
        return sysOperationLogMapper.selectDetailById(id);
    }

    /**
     * 批量记录日志
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void batchRecordLogs(List<SysOperationLog> logs) {
        if (logs != null && !logs.isEmpty()) {
            // 为每条日志设置操作时间
            LocalDateTime now = LocalDateTime.now();
            logs.forEach(log -> log.setOperationTime(now));
            sysOperationLogMapper.batchInsert(logs);
        }
    }

    /**
     * 清理过期日志
     */
    @Override
    @Transactional
    public int cleanExpiredLogs(Integer days) {
        if (days == null || days <= 0) {
            throw new IllegalArgumentException("保留天数必须大于0");
        }
        return sysOperationLogMapper.cleanExpiredLogs(days);
    }
}
