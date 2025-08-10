package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.LogicRepository;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface LogicRepositoryService extends IService<LogicRepository> {

    /**
     * 分页查询逻辑仓库（使用Entity作为查询参数）
     */
    IPage<LogicRepository> selectPage(Page<LogicRepository> page, LogicRepository queryEntity);

    /**
     * 根据物理仓库ID查询逻辑仓库列表
     */
    List<LogicRepository> getByRepositoryId(Integer repositoryId);

    /**
     * 检查逻辑仓库编码在物理仓库内是否唯一
     */
    LogicRepository getByCode(Integer repositoryId, String logicRepositoryCode);

    /**
     * 新增逻辑仓库
     */
    boolean saveLogicRepository(LogicRepository logicRepository);

    /**
     * 更新逻辑仓库
     */
    boolean updateLogicRepository(LogicRepository logicRepository);

    /**
     * 删除逻辑仓库
     */
    boolean removeLogicRepositoryById(Integer id);

}
