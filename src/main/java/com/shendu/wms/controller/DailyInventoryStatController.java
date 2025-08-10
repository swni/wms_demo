package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.DailyInventoryStat;
import com.shendu.wms.service.DailyInventoryStatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

/**
 * 每日库存统计控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/daily-inventory")
//@Api(tags = "每日库存统计接口")
public class DailyInventoryStatController {

    @Resource
    private DailyInventoryStatService dailyInventoryStatService;

    /**
     * 分页查询库存统计数据
     */
    @GetMapping("/page")
//    @ApiOperation("分页查询库存统计数据")
    public Result<IPage<DailyInventoryStat>> queryPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
           @RequestParam(required = false) Integer repositoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        IPage<DailyInventoryStat> page = dailyInventoryStatService.queryPage(
                pageNum, pageSize, repositoryId, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 生成指定日期的统计数据
     */
    @PostMapping("/generate/{date}")
//    @ApiOperation("生成指定日期的统计数据")
    public Result<Boolean> generateStatData(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        boolean result = dailyInventoryStatService.generateStatData(date);
        return Result.success(result);
    }

    /**
     * 批量生成统计数据
     */
    @PostMapping("/generate/batch")
//    @ApiOperation("批量生成统计数据")
    public Result<Boolean> batchGenerateStatData(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        boolean result = dailyInventoryStatService.batchGenerateStatData(startDate, endDate);
        return Result.success(result);
    }

    /**
     * 查询指定仓库指定日期范围的统计数据
     */
    @GetMapping("/range")
//    @ApiOperation("查询指定仓库指定日期范围的统计数据")
    public Result<List<DailyInventoryStat>> queryByRange(
            @RequestParam Integer repositoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<DailyInventoryStat> list = dailyInventoryStatService.queryByRepoAndDateRange(
                repositoryId, startDate, endDate);
        return Result.success(list);
    }
}
