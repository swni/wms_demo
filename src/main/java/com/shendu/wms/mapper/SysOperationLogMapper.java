package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.SysOperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统操作日志Mapper接口
 * 提供日志的数据库操作方法
 */
@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLog> {

    /**
     * 分页查询系统操作日志
     * @param page 分页参数
     * @param module 模块名称(可选)
     * @param operatorId 操作人ID(可选)
     * @param startTime 开始时间(可选)
     * @param endTime 结束时间(可选)
     * @return 分页日志列表
     */
    IPage<SysOperationLog> selectPage(Page<SysOperationLog> page,
                                      @Param("module") String module,
                                      @Param("operatorId") Integer operatorId,
                                      @Param("startTime") String startTime,
                                      @Param("endTime") String endTime);

    /**
     * 根据ID查询日志详情
     * @param id 日志ID
     * @return 日志详情
     */
    SysOperationLog selectDetailById(@Param("id") Long id);

    /**
     * 批量插入日志
     * @param list 日志列表
     * @return 插入成功的记录数
     */
    int batchInsert(@Param("list") List<SysOperationLog> list);

    /**
     * 清理过期日志
     * @param days 保留天数，清理days天前的日志
     * @return 清理的记录数
     */
    int cleanExpiredLogs(@Param("days") Integer days);
}
