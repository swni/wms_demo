package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日库存统计表实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("daily_inventory_stat")
public class DailyInventoryStat {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 统计日期
     */
    private LocalDate statDate;

    /**
     * 物理仓库ID
     */
    private Integer repositoryId;

    /**
     * 物理仓库编码
     */
    private String repositoryCode;

    /**
     * 当日入库总数
     */
    private Integer inCount;

    /**
     * 当日出库总数
     */
    private Integer outCount;

    /**
     * 当日期初库存
     */
    private Integer beginStock;

    /**
     * 当日期末库存
     */
    private Integer endStock;

    /**
     * 记录创建时间
     */
    private LocalDateTime createTime;

    /**
     * 记录更新时间
     */
    private LocalDateTime updateTime;

    private String sku;
}
