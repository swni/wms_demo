package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.StorageLocation;

import java.util.List;
import java.util.Optional;

public interface StorageLocationService extends IService<StorageLocation> {

    /**
     * 根据物理仓库ID和库位编码查询
     */
    Optional<StorageLocation> findByCodeAndRepoId(Integer repositoryId, String storageLocationCode);

    /**
     * 根据物理仓库ID查询所有库位
     */
    List<StorageLocation> findByRepositoryId(Integer repositoryId);

    /**
     * 根据逻辑仓库ID查询所有库位
     */
    List<StorageLocation> findByLogicRepositoryId(Integer logicRepositoryId);

    /**
     * 分页查询
     */
    IPage<StorageLocation> findPage(Page<StorageLocation> page,
                                    Integer repositoryId,
                                    Integer logicRepositoryId,
                                    String storageLocationCode,
                                    String storageLocationName);

    /**
     * 创建库位
     */
    StorageLocation createStorageLocation(StorageLocation storageLocation);

    /**
     * 更新库位
     */
    StorageLocation updateStorageLocation(StorageLocation storageLocation);

    /**
     * 删除库位
     */
    void deleteStorageLocation(List<Integer> ids);
}
