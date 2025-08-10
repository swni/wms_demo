package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.shendu.wms.entity.RepositoryStorage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RepositoryStorageMapper extends BaseMapper<RepositoryStorage> {

    /**
     * 根据物理仓库ID查询库存列表
     */
    List<RepositoryStorage> selectByRepositoryId(@Param("repositoryId") Integer repositoryId);

    /**
     * 根据物理仓库ID和SKU查询库存
     */
    RepositoryStorage selectByRepoAndSku(
            @Param("repositoryId") Integer repositoryId,
            @Param("sku") String sku);

    /**
     * 更新库存数量（用于库存变动）
     */
    int updateStock(
            @Param("id") Integer id,
            @Param("productCountChange") int productCountChange,
            @Param("lockedCountChange") int lockedCountChange);
}
