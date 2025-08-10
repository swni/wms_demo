package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.Logging;
import com.shendu.wms.service.LoggingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存变动日志Controller
 */
@RestController
@RequestMapping("/api/logging")
public class LoggingController {

    private final LoggingService loggingService;

    public LoggingController(LoggingService loggingService) {
        this.loggingService = loggingService;
    }

    /**
     * 分页查询库存变动日志
     */
    @GetMapping
    public Result<IPage<Logging>> getLoggingList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderCode,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer repositoryId,
            @RequestParam(required = false) Integer logicRepositoryId,
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) Integer result,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        Page<Logging> page = new Page<>(pageNum, pageSize);
        IPage<Logging> logPage = loggingService.queryPage(page, orderCode, orderType,
                repositoryId, logicRepositoryId, sku,
                result, startTime, endTime);

        return Result.success(logPage);
    }

    /**
     * 根据订单查询相关库存日志
     */
    @GetMapping("/by-order")
    public Result<List<Logging>> getLogsByOrder(
            @RequestParam String orderCode,
            @RequestParam Integer orderType) {

        if (orderCode == null || orderCode.trim().isEmpty()) {
            return Result.error("订单编号不能为空");
        }
        if (orderType == null) {
            return Result.error("订单类型不能为空");
        }

        List<Logging> logs = loggingService.getByOrder(orderCode, orderType);
        return Result.success(logs);
    }

    /**
     * 根据SKU查询库存变动记录
     */
    @GetMapping("/by-sku")
    public Result<List<Logging>> getLogsBySku(
            @RequestParam String sku,
            @RequestParam(required = false) Integer repositoryId) {

        if (sku == null || sku.trim().isEmpty()) {
            return Result.error("SKU不能为空");
        }

        List<Logging> logs = loggingService.getBySku(sku, repositoryId);
        return Result.success(logs);
    }
}
