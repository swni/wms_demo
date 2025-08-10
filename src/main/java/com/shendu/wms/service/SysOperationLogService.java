package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.SysOperationLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统操作日志服务接口
 * 定义日志记录和查询的业务方法
 */
public interface SysOperationLogService {

    /**
     * 记录系统操作日志
     * @param operatorId 操作人ID
     * @param operatorName 操作人姓名
     * @param module 操作模块
     * @param operationType 操作类型
     * @param description 操作描述
     * @param requestParams 请求参数
     * @param beforeData 操作前数据
     * @param afterData 操作后数据
     * @param result 操作结果
     * @param errorMsg 错误信息
     */
    void recordLog(Integer operatorId,
                   String operatorName,
                   String module,
                   String operationType,
                   String description,
                   String requestParams,
                   String beforeData,
                   String afterData,
                   String result,
                   String errorMsg);

    /**
     * 分页查询系统操作日志
     * @param page 分页参数
     * @param module 模块名称
     * @param operatorId 操作人ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页日志列表
     */
    IPage<SysOperationLog> queryLogPage(Page<SysOperationLog> page,
                                        String module,
                                        Integer operatorId,
                                        LocalDateTime startTime,
                                        LocalDateTime endTime);

    /**
     * 根据ID查询日志详情
     * @param id 日志ID
     * @return 日志详情
     */
    SysOperationLog getLogDetail(Long id);

    /**
     * 批量记录日志
     * @param logs 日志列表
     */
    void batchRecordLogs(List<SysOperationLog> logs);

    /**
     * 清理过期日志
     * @param days 保留天数
     * @return 清理的记录数
     */
    int cleanExpiredLogs(Integer days);
}
