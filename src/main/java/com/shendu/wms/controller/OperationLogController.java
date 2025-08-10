package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.OperationLog;
import com.shendu.wms.service.OperationLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志查询控制器
 */
@RestController
@RequestMapping("/api/operation-log")
public class OperationLogController {

    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    /**
     * 分页查询操作日志
     */
    @GetMapping
    public Result<IPage<OperationLog>> getOperationLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        IPage<OperationLog> logPage = operationLogService.queryLogPage(
                page, module, operationType, operatorName, result, startTime, endTime);

        return Result.success(logPage);
    }

    /**
     * 根据ID查询日志详情
     */
    @GetMapping("/detail")
    public Result<OperationLog> getLogDetail(@RequestParam Integer id) {
        OperationLog log = operationLogService.getById(id);
        if (log == null) {
            return Result.error("日志记录不存在");
        }
        return Result.success(log);
    }
}
