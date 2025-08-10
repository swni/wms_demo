package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.StorageLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface StorageLocationMapper extends BaseMapper<StorageLocation> {

    Optional<StorageLocation> selectByCodeAndRepoId(@Param("repositoryId") Integer repositoryId,
                                                    @Param("storageLocationCode") String storageLocationCode);

    List<StorageLocation> selectByRepositoryId(@Param("repositoryId") Integer repositoryId);

    List<StorageLocation> selectByLogicRepositoryId(@Param("logicRepositoryId") Integer logicRepositoryId);

    IPage<StorageLocation> selectPage(Page<StorageLocation> page,
                                      @Param("repositoryId") Integer repositoryId,
                                      @Param("logicRepositoryId") Integer logicRepositoryId,
                                      @Param("storageLocationCode") String storageLocationCode,
                                      @Param("storageLocationName") String storageLocationName);
}
