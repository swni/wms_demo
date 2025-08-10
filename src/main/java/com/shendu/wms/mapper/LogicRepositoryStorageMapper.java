package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.LogicRepositoryStorage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LogicRepositoryStorageMapper extends BaseMapper<LogicRepositoryStorage> {


    /**
     * 根据逻辑仓库ID查询库存列表
     */
    List<LogicRepositoryStorage> selectByLogicRepositoryId(@Param("logicRepositoryId") Integer logicRepositoryId);

    /**
     * 根据逻辑仓库ID和SKU查询库存
     */
    LogicRepositoryStorage selectByLogicRepoAndSku(
            @Param("logicRepositoryId") Integer logicRepositoryId,
            @Param("sku") String sku);

    /**
     * 更新库存数量（用于库存变动）
     */
    int updateStock(
            @Param("id") Integer id,
            @Param("productCountChange") int productCountChange,
            @Param("lockedCountChange") int lockedCountChange);
}
