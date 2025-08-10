package com.shendu.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.DailyInventoryStat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 每日库存统计服务接口
 */
public interface DailyInventoryStatService extends IService<DailyInventoryStat> {

    /**
     * 分页查询库存统计数据
     */
    IPage<DailyInventoryStat> queryPage(Integer pageNum,
                                        Integer pageSize,
                                        Integer repositoryId,
                                        LocalDate startDate,
                                        LocalDate endDate);

    /**
     * 生成指定日期的库存统计数据
     */
    boolean generateStatData(LocalDate statDate);

    /**
     * 批量生成指定日期范围的库存统计数据
     */
    boolean batchGenerateStatData(LocalDate startDate, LocalDate endDate);

    /**
     * 查询指定仓库指定日期范围的统计数据
     */
    List<DailyInventoryStat> queryByRepoAndDateRange(Integer repositoryId,
                                                     LocalDate startDate,
                                                     LocalDate endDate);
}
