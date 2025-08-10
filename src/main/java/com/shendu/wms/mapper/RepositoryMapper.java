package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.shendu.wms.entity.Repository;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RepositoryMapper extends BaseMapper<Repository> {

    /**
     * 分页查询物理仓库
     */
    IPage<Repository> selectRepositoryPage(IPage<Repository> page, @Param(Constants.WRAPPER) Wrapper<Repository> queryWrapper);

    /**
     * 根据编码查询物理仓库
     */
    Repository selectByCode(@Param("repositoryCode") String repositoryCode);

    /**
     * 查询使用该逻辑仓库作为默认的物理仓库数量
     */
    int countByDefaultLogicRepo(@Param("logicRepositoryId") Integer logicRepositoryId);
}
