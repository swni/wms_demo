package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.LogicRepository;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LogicRepositoryMapper extends BaseMapper<LogicRepository> {

    /**
     * 根据物理仓库ID查询所有逻辑仓库
     */
    List<LogicRepository> selectByRepositoryId(@Param("repositoryId") Integer repositoryId);

    /**
     * 检查同一物理仓库内编码是否存在
     */
    LogicRepository selectByCode(
            @Param("repositoryId") Integer repositoryId,
            @Param("code") String logicRepositoryCode);
}
