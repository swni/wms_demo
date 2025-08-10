package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.entity.DailyInventoryStat;
import com.shendu.wms.entity.Logging;
import com.shendu.wms.mapper.DailyInventoryStatMapper;
import com.shendu.wms.mapper.LoggingMapper;
import com.shendu.wms.service.DailyInventoryStatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 每日库存统计服务实现
 */
@Slf4j
@Service
public class DailyInventoryStatServiceImpl extends ServiceImpl<DailyInventoryStatMapper, DailyInventoryStat>
        implements DailyInventoryStatService {

    @Resource
    private DailyInventoryStatMapper dailyInventoryStatMapper;
    @Resource
    private LoggingMapper loggingMapper;

    @Override
    public IPage<DailyInventoryStat> queryPage(Integer pageNum, Integer pageSize,
                                               Integer repositoryId, LocalDate startDate, LocalDate endDate) {
        Page<DailyInventoryStat> page = new Page<>(pageNum, pageSize);
        return dailyInventoryStatMapper.queryByPage(page, repositoryId, startDate, endDate);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean generateStatData(LocalDate statDate) {
        log.info("开始生成{}的库存统计数据", statDate);
        if (statDate == null) {
            // 3. 计算期初库存（前一天的期末库存）
            statDate = LocalDate.now().plusDays(1);
        }

        // 1. 先删除当天已存在的数据（如果需要重新生成）
        // 实际实现中需要根据statDate删除对应数据

        // 2. 从流水表计算统计数据
        // 这里是核心逻辑：从logging表按repository_id分组统计
        // 计算in_count(operated_storage_count正数之和)
        // 计算out_count(operated_storage_count负数绝对值之和)
        // 计算end_stock(当日最后库存)

        List<Logging> loggingList = this.loggingMapper.selectList(
                new LambdaQueryWrapper<Logging>()
                        .isNull(Logging::getStorageLocationId)
                        .isNotNull(Logging::getSku)
                        .isNotNull(Logging::getRepositoryId)
                        .isNull(Logging::getLogicRepositoryId)
                        .between(Logging::getCreateAt, LocalDate.now().atStartOfDay(), LocalDate.now().plusDays(1).atStartOfDay())
        );

        List<DailyInventoryStat> today = this.baseMapper.selectList(
                new LambdaQueryWrapper<DailyInventoryStat>()
                        .between(DailyInventoryStat::getCreateTime, LocalDate.now().atStartOfDay(), LocalDate.now().plusDays(1).atStartOfDay())
        );

        if (today != null && !today.isEmpty()) {
            this.baseMapper.deleteByIds(today.stream().map(DailyInventoryStat::getId).collect(Collectors.toList()));
        }

        List<DailyInventoryStat> yesterdayStatus = this.baseMapper.selectList(
                new LambdaQueryWrapper<DailyInventoryStat>()
                        .between(DailyInventoryStat::getCreateTime, LocalDate.now().minusDays(1).atStartOfDay(), LocalDate.now().atStartOfDay())
        );

        Map<String, List<DailyInventoryStat>> collect;
        if (yesterdayStatus != null && !yesterdayStatus.isEmpty()) {
            collect = yesterdayStatus.stream().collect(Collectors.groupingBy(item -> item.getRepositoryId() + "@" + item.getSku()));
        } else {
            collect = new HashMap<>();
        }

        LocalDate localDate = statDate.minusDays(1);
        loggingList.stream().collect(Collectors.groupingBy(item -> item.getRepositoryId() + "@" + item.getSku())).forEach((k, v) -> {
                    List<DailyInventoryStat> dailyInventoryStats = collect.get(k);
                    int yesterdayStock = 0;
                    if (dailyInventoryStats != null && !dailyInventoryStats.isEmpty()) {
                        DailyInventoryStat yesterdayData = dailyInventoryStats.get(0);
                        yesterdayStock = yesterdayData.getEndStock();
                    }
                    int todayInbound = v.stream().filter(item -> item.getOperatedStorageCount() > 0).mapToInt(Logging::getOperatedStorageCount).sum();
                    int todayOutbound = v.stream().filter(item -> item.getOperatedStorageCount() < 0).mapToInt(Logging::getOperatedStorageCount).sum();
                    int todayStock = yesterdayStock + todayOutbound + todayInbound;
                    Logging logging = v.get(0);

                    this.baseMapper.insert(
                            DailyInventoryStat.builder()
                                    .inCount(todayInbound)
                                    .outCount(todayOutbound)
                                    .beginStock(yesterdayStock)
                                    .endStock(todayStock)
                                    .repositoryId(logging.getRepositoryId())
                                    .sku(logging.getSku())
                                    .statDate(localDate)
                                    .createTime(LocalDateTime.now())
                                    .updateTime(LocalDateTime.now())
                                    .build()
                    );
                }
        );


        // 4. 保存统计数据
        // 实际实现中需要批量插入计算好的数据


        log.info("完成生成{}的库存统计数据", statDate);
        return true;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean batchGenerateStatData(LocalDate startDate, LocalDate endDate) {
        log.info("开始批量生成{}至{}的库存统计数据", startDate, endDate);

        // 循环生成每一天的统计数据
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            generateStatData(currentDate);
            currentDate = currentDate.plusDays(1);
        }

        log.info("完成批量生成{}至{}的库存统计数据", startDate, endDate);
        return true;
    }

    @Override
    public List<DailyInventoryStat> queryByRepoAndDateRange(Integer repositoryId,
                                                            LocalDate startDate, LocalDate endDate) {
        return dailyInventoryStatMapper.queryByPage(new Page<>(1, Integer.MAX_VALUE),
                repositoryId, startDate, endDate).getRecords();
    }
}
