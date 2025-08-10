package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志实体类
 * 记录用户在系统中的关键操作
 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作人ID
     */
    private Integer operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 操作模块(如：inventory, order, user等)
     */
    private String module;

    /**
     * 操作类型(如：CREATE, UPDATE, DELETE, IMPORT, EXPORT等)
     */
    private String operationType;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 操作IP地址
     */
    private String ipAddress;

    /**
     * 操作URL
     */
    private String operationUrl;

    /**
     * 请求参数
     */
    private String requestParams;

    /**
     * 操作前数据
     */
    private String beforeData;

    /**
     * 操作后数据
     */
    private String afterData;

    /**
     * 操作结果(SUCCESS/FAIL)
     */
    private String result;

    /**
     * 错误信息(操作失败时记录)
     */
    private String errorMsg;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;
}
