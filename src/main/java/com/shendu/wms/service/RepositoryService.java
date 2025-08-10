package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.Repository;

import javax.validation.constraints.NotNull;

public interface RepositoryService extends IService<Repository> {

    /**
     * 分页查询物理仓库
     */
    IPage<Repository> selectRepositoryPage(Page<Repository> page, Repository queryEntity);

    /**
     * 根据编码查询物理仓库
     */
    Repository getByCode(String repositoryCode);

    /**
     * 新增物理仓库
     */
    boolean saveRepository(Repository repository);

    /**
     * 更新物理仓库
     */
    boolean updateRepository(Repository repository);

    /**
     * 删除物理仓库
     */
    boolean removeRepositoryById(Integer id);

    /**
     * 检查逻辑仓库是否被用作默认仓库
     */
    boolean isUsedAsDefault(Integer logicRepositoryId);

}
