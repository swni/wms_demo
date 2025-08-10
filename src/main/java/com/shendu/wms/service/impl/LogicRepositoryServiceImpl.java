package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.entity.LogicRepository;
import com.shendu.wms.entity.Repository;
import com.shendu.wms.mapper.LogicRepositoryMapper;
import com.shendu.wms.service.LogicRepositoryService;
import com.shendu.wms.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LogicRepositoryServiceImpl extends ServiceImpl<LogicRepositoryMapper, LogicRepository> implements LogicRepositoryService {

    @Autowired
    private RepositoryService repositoryService;

    @Override
    public IPage<LogicRepository> selectPage(Page<LogicRepository> page, LogicRepository queryEntity) {
        LambdaQueryWrapper<LogicRepository> wrapper = new LambdaQueryWrapper<>();

        if (queryEntity != null) {
            // 根据实体中的非空字段构建查询条件
            if (queryEntity.getRepositoryId() != null) {
                wrapper.eq(LogicRepository::getRepositoryId, queryEntity.getRepositoryId());
            }
            if (queryEntity.getLogicRepositoryCode() != null) {
                wrapper.like(LogicRepository::getLogicRepositoryCode, queryEntity.getLogicRepositoryCode());
            }
            if (queryEntity.getLogicRepositoryName() != null) {
                wrapper.like(LogicRepository::getLogicRepositoryName, queryEntity.getLogicRepositoryName());
            }
            if (queryEntity.getPickingOrder() != null) {
                wrapper.eq(LogicRepository::getPickingOrder, queryEntity.getPickingOrder());
            }
        }

        // 只查询未删除的数据
        wrapper.eq(LogicRepository::getDeleted, 0)
                .orderByAsc(LogicRepository::getPickingOrder)
                .orderByDesc(LogicRepository::getUpdateAt);

        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<LogicRepository> getByRepositoryId(Integer repositoryId) {
        return baseMapper.selectByRepositoryId(repositoryId);
    }

    @Override
    public LogicRepository getByCode(Integer repositoryId, String logicRepositoryCode) {
        return baseMapper.selectByCode(repositoryId, logicRepositoryCode);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveLogicRepository(LogicRepository logicRepository) {
        // 1. 验证物理仓库是否存在
        Repository repository = repositoryService.getById(logicRepository.getRepositoryId());
        if (repository == null || repository.getDeleted() == 1) {
            throw new RuntimeException("物理仓库不存在或已被删除");
        }

        // 2. 验证编码在同一物理仓库内是否唯一
        LogicRepository existing = getByCode(
                logicRepository.getRepositoryId(),
                logicRepository.getLogicRepositoryCode()
        );
        if (existing != null) {
            throw new RuntimeException("同一物理仓库内逻辑仓库编码已存在: " + logicRepository.getLogicRepositoryCode());
        }

        return save(logicRepository);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateLogicRepository(LogicRepository logicRepository) {
        // 1. 验证记录是否存在
        LogicRepository old = getById(logicRepository.getId());
        if (old == null) {
            throw new RuntimeException("逻辑仓库不存在");
        }

        // 2. 如果变更了物理仓库或编码，需要重新验证
        if (!old.getRepositoryId().equals(logicRepository.getRepositoryId()) ||
                !old.getLogicRepositoryCode().equals(logicRepository.getLogicRepositoryCode())) {

            LogicRepository existing = getByCode(
                    logicRepository.getRepositoryId(),
                    logicRepository.getLogicRepositoryCode()
            );
            if (existing != null && !existing.getId().equals(logicRepository.getId())) {
                throw new RuntimeException("同一物理仓库内逻辑仓库编码已被占用: " + logicRepository.getLogicRepositoryCode());
            }
        }

        return updateById(logicRepository);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean removeLogicRepositoryById(Integer id) {
        // 1. 检查是否有关联的库存记录
        // 实际业务中应检查logic_repository_storage、location_storage等关联表

        // 2. 检查是否是物理仓库的默认逻辑仓库
        LogicRepository logicRepo = getById(id);
        if (logicRepo != null) {
            Repository repository = repositoryService.getById(logicRepo.getRepositoryId());
            if (repository != null && logicRepo.getId().equals(repository.getDefaultLogicRepositoryId())) {
                throw new RuntimeException("该逻辑仓库是物理仓库的默认分区，不能删除");
            }
        }

        return removeById(id);
    }
}
