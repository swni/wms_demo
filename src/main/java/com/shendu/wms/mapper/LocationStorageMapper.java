package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.LocationStorage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LocationStorageMapper extends BaseMapper<LocationStorage> {

    /**
     * 根据库位ID查询库存列表
     */
    List<LocationStorage> selectByStorageLocationId(@Param("storageLocationId") Integer storageLocationId);

    /**
     * 根据逻辑仓库ID查询库存列表
     */
    List<LocationStorage> selectByLogicRepositoryId(@Param("logicRepositoryId") Integer logicRepositoryId);

    /**
     * 根据库位ID和SKU查询库存
     */
    LocationStorage selectByLocationAndSku(
            @Param("storageLocationId") Integer storageLocationId,
            @Param("sku") String sku);

    /**
     * 更新库存数量（用于库存变动）
     */
    int updateStock(
            @Param("id") Integer id,
            @Param("productCountChange") int productCountChange,
            @Param("lockedCountChange") int lockedCountChange);

    List<LocationStorage> selectByLogicRepoAndSku(@Param("logicRepositoryId") Integer logicRepositoryId, @Param("sku") String sku);
}
