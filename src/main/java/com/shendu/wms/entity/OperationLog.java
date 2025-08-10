package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志实体类
 * 对应数据库表sys_operation_log
 */
@Data
@TableName("sys_operation_log")
public class OperationLog {
    /**
     * 日志记录唯一标识，自增主键
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 操作人ID，关联系统用户表(users)的id字段
     */
    private Integer operatorId;

    /**
     * 操作人姓名，冗余存储避免用户表数据变更导致日志信息失效
     */
    private String operatorName;

    /**
     * 操作所属模块，如：outbound_order(出库单)、move_storage(移位单)、product(商品)等
     */
    private String module;

    /**
     * 操作类型：ADD(新增)、UPDATE(更新)、DELETE(删除)、BATCH(批量操作)
     */
    private String operationType;

    /**
     * 操作描述，如："创建销售出库单"、"更新商品移位数量"、"删除无效预占记录"
     */
    private String description;

    /**
     * 操作执行时间，带时区的时间戳
     */
    private LocalDateTime operationTime;

    /**
     * 操作客户端IP地址
     */
    private String ipAddress;

    /**
     * 操作请求的接口URL
     */
    private String operationUrl;

    /**
     * 请求参数，JSON格式存储
     */
    private String requestParams;

    /**
     * 操作前数据，JSON格式存储
     */
    private String beforeData;

    /**
     * 操作后数据，JSON格式存储
     */
    private String afterData;

    /**
     * 操作结果：SUCCESS(成功)、FAIL(失败)
     */
    private String result;

    /**
     * 错误信息，仅当result为FAIL时记录
     */
    private String errorMsg;
}
