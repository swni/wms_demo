package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.MoveStorageDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 移位单明细Mapper接口
 */
@Mapper
public interface MoveStorageDetailMapper extends BaseMapper<MoveStorageDetail> {

    /**
     * 根据移位单ID查询明细
     */
    List<MoveStorageDetail> selectByMoveStorageId(@Param("moveStorageId") Integer moveStorageId);

    /**
     * 批量插入明细
     */
    int batchInsert(@Param("details") List<MoveStorageDetail> details);
}
