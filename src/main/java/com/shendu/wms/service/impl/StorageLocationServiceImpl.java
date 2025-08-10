package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.ErrorCode;
import com.shendu.wms.common.exception.BusinessException;
import com.shendu.wms.entity.LogicRepository;
import com.shendu.wms.entity.StorageLocation;
import com.shendu.wms.mapper.StorageLocationMapper;
import com.shendu.wms.service.StorageLocationService;
import com.shendu.wms.service.LogicRepositoryService;
import com.shendu.wms.service.RepositoryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StorageLocationServiceImpl extends ServiceImpl<StorageLocationMapper, StorageLocation> implements StorageLocationService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private LogicRepositoryService logicRepositoryService;

    @Override
    public Optional<StorageLocation> findByCodeAndRepoId(Integer repositoryId, String storageLocationCode) {
        return baseMapper.selectByCodeAndRepoId(repositoryId, storageLocationCode);
    }

    @Override
    public List<StorageLocation> findByRepositoryId(Integer repositoryId) {
        return baseMapper.selectByRepositoryId(repositoryId);
    }

    @Override
    public List<StorageLocation> findByLogicRepositoryId(Integer logicRepositoryId) {
        return baseMapper.selectByLogicRepositoryId(logicRepositoryId);
    }

    @Override
    public IPage<StorageLocation> findPage(Page<StorageLocation> page,
                                           Integer repositoryId,
                                           Integer logicRepositoryId,
                                           String storageLocationCode,
                                           String storageLocationName) {
        LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<StorageLocation>()
                .eq(repositoryId != null, StorageLocation::getRepositoryId, repositoryId)
                .eq(logicRepositoryId != null, StorageLocation::getRepositoryId, repositoryId)
                .eq(StringUtils.isNotEmpty(storageLocationCode), StorageLocation::getRepositoryId, storageLocationCode)
                .eq(StringUtils.isNotEmpty(storageLocationName), StorageLocation::getRepositoryId, storageLocationName)
                .orderByAsc(StorageLocation::getPickingSerial);
        return baseMapper.selectPage(page, wrapper);
    }

    @Transactional
    @Override
    public StorageLocation createStorageLocation(StorageLocation storageLocation) {
        Integer repositoryId = storageLocation.getRepositoryId();
        Integer logicRepositoryId = storageLocation.getLogicRepositoryId();

        // 检查物理仓库是否存在
//        if (!repositoryService.existsById(repositoryId)) {
//            throw new BusinessException(ErrorCode.NOT_FOUND, "物理仓库不存在");
//        }

        // 检查逻辑仓库是否存在
        LogicRepository logicRepository = logicRepositoryService.getById(logicRepositoryId);
        if (logicRepository == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "逻辑仓库不存在");
        }

        // 检查逻辑仓库是否属于指定的物理仓库
        if (!logicRepository.getRepositoryId().equals(repositoryId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "逻辑仓库不属于指定的物理仓库");
        }

        // 检查同一物理仓库下库位编码是否已存在
        if (findByCodeAndRepoId(repositoryId, storageLocation.getStorageLocationCode()).isPresent()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "同一物理仓库下库位编码已存在");
        }

        save(storageLocation);
        return storageLocation;
    }

    @Transactional
    @Override
    public StorageLocation updateStorageLocation(StorageLocation storageLocation) {
        if (storageLocation.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "库位ID不能为空");
        }

        // 检查库位是否存在
        StorageLocation existingLocation = getById(storageLocation.getId());
        if (existingLocation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "库位不存在");
        }

        Integer repositoryId = storageLocation.getRepositoryId();
        Integer logicRepositoryId = storageLocation.getLogicRepositoryId();

        // 检查物理仓库是否存在
//        if (!repositoryService.existsById(repositoryId)) {
//            throw new BusinessException(ErrorCode.NOT_FOUND, "物理仓库不存在");
//        }

        // 检查逻辑仓库是否存在
        LogicRepository logicRepository = logicRepositoryService.getById(logicRepositoryId);
        if (logicRepository == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "逻辑仓库不存在");
        }

        // 检查逻辑仓库是否属于指定的物理仓库
        if (!logicRepository.getRepositoryId().equals(repositoryId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "逻辑仓库不属于指定的物理仓库");
        }

        // 如果库位编码或所属物理仓库变更，检查新编码是否已存在
        if ((!existingLocation.getRepositoryId().equals(repositoryId) ||
                !existingLocation.getStorageLocationCode().equals(storageLocation.getStorageLocationCode())) &&
                findByCodeAndRepoId(repositoryId, storageLocation.getStorageLocationCode()).isPresent()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "同一物理仓库下库位编码已存在");
        }

        updateById(storageLocation);
        return storageLocation;
    }

    @Transactional
    @Override
    public void deleteStorageLocation(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "库位ID不能为空");
        }

//        StorageLocation storageLocation = getById(id);
//        if (storageLocation == null) {
//            throw new BusinessException(ErrorCode.NOT_FOUND, "库位不存在");
//        }

        // TODO: 检查是否有关联的库存记录，如果有则不允许删除或处理关联关系

        removeByIds(ids);
    }
}
