package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.MoveStorage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 移位单Mapper接口
 */
@Mapper
public interface MoveStorageMapper extends BaseMapper<MoveStorage> {

    /**
     * 根据单号查询移位单
     */
    MoveStorage selectByCode(@Param("moveStorageCode") String moveStorageCode);

    /**
     * 根据仓库ID和状态查询移位单
     */
    List<MoveStorage> selectByRepositoryAndStatus(@Param("repositoryId") Integer repositoryId, @Param("status") Integer status);
}
