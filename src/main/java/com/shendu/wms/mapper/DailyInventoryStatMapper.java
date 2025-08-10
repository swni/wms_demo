package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.entity.DailyInventoryStat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日库存统计Mapper
 */
@Mapper
public interface DailyInventoryStatMapper extends BaseMapper<DailyInventoryStat> {

    /**
     * 分页查询库存统计数据
     */
    IPage<DailyInventoryStat> queryByPage(Page<DailyInventoryStat> page,
                                          @Param("repositoryId") Integer repositoryId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    /**
     * 根据日期和仓库ID查询统计数据
     */
    DailyInventoryStat getByDateAndRepo(@Param("statDate") LocalDate statDate,
                                        @Param("repositoryId") Integer repositoryId);

    /**
     * 批量插入或更新统计数据
     */
    int batchInsertOrUpdate(@Param("list") List<DailyInventoryStat> list);
}
