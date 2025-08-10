package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.entity.LogicRepository;
import com.shendu.wms.entity.Repository;
import com.shendu.wms.mapper.RepositoryMapper;
import com.shendu.wms.service.LogicRepositoryService;
import com.shendu.wms.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepositoryServiceImpl extends ServiceImpl<RepositoryMapper, Repository> implements RepositoryService {

    @Autowired
    private LogicRepositoryService logicRepositoryService;

    @Override
    public IPage<Repository> selectRepositoryPage(Page<Repository> page, Repository queryEntity) {
        LambdaQueryWrapper<Repository> wrapper = new LambdaQueryWrapper<>();

        if (queryEntity != null) {
            if (queryEntity.getRepositoryCode() != null) {
                wrapper.like(Repository::getRepositoryCode, queryEntity.getRepositoryCode());
            }
            if (queryEntity.getRepositoryName() != null) {
                wrapper.like(Repository::getRepositoryName, queryEntity.getRepositoryName());
            }
            if (queryEntity.getPickingOrder() != null) {
                wrapper.eq(Repository::getPickingOrder, queryEntity.getPickingOrder());
            }
        }

        wrapper.eq(Repository::getDeleted, 0)
                .orderByDesc(Repository::getUpdateAt);

        return baseMapper.selectRepositoryPage(page, wrapper);
    }

    @Override
    public Repository getByCode(String repositoryCode) {
        return baseMapper.selectByCode(repositoryCode);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveRepository(Repository repository) {
        // 1. 验证编码唯一性
        Repository existing = getByCode(repository.getRepositoryCode());
        if (existing != null) {
            throw new RuntimeException("仓库编码已存在: " + repository.getRepositoryCode());
        }

        // 2. 验证默认逻辑仓库是否存在且属于当前仓库
        if (repository.getDefaultLogicRepositoryId() != null) {
            LogicRepository logicRepo = logicRepositoryService.getById(repository.getDefaultLogicRepositoryId());
            if (logicRepo == null || logicRepo.getDeleted() == 1) {
                throw new RuntimeException("默认逻辑仓库不存在或已被删除");
            }
            // 新建仓库时还没有ID，所以不需要验证归属关系
        }

        return save(repository);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateRepository(Repository repository) {
        // 1. 验证记录是否存在
        Repository old = getById(repository.getId());
        if (old == null) {
            throw new RuntimeException("物理仓库不存在");
        }

        // 2. 验证编码唯一性
        if (!old.getRepositoryCode().equals(repository.getRepositoryCode())) {
            Repository existing = getByCode(repository.getRepositoryCode());
            if (existing != null && !existing.getId().equals(repository.getId())) {
                throw new RuntimeException("仓库编码已被占用: " + repository.getRepositoryCode());
            }
        }

        // 3. 验证默认逻辑仓库是否存在且属于当前仓库
        if (repository.getDefaultLogicRepositoryId() != null) {
            LogicRepository logicRepo = logicRepositoryService.getById(repository.getDefaultLogicRepositoryId());
            if (logicRepo == null || logicRepo.getDeleted() == 1) {
                throw new RuntimeException("默认逻辑仓库不存在或已被删除");
            }
            if (!logicRepo.getRepositoryId().equals(repository.getId())) {
                throw new RuntimeException("默认逻辑仓库不属于当前物理仓库");
            }
        }

        return updateById(repository);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean removeRepositoryById(Integer id) {
        // 1. 检查是否有关联的逻辑仓库
        LambdaQueryWrapper<LogicRepository> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogicRepository::getRepositoryId, id)
                .eq(LogicRepository::getDeleted, 0);
        long count = logicRepositoryService.count(wrapper);
        if (count > 0) {
            throw new RuntimeException("该物理仓库下存在逻辑仓库，无法删除");
        }

        // 2. 执行删除
        return removeById(id);
    }

    @Override
    public boolean isUsedAsDefault(Integer logicRepositoryId) {
        return baseMapper.countByDefaultLogicRepo(logicRepositoryId) > 0;
    }
}
