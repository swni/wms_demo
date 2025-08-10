package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 库存变动日志实体类
 * 记录与库存相关的所有操作变动
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("logging")
public class Logging {
    private static final long serialVersionUID = 1L;

    /**
     * 日志ID，自增主键
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 关联单据编号
     */
    private String orderCode;

    /**
     * 订单类型：1-入库单，2-出库单，3-移位单
     */
    private Integer orderType;

    /**
     * 流水类型
     */
//    private Integer loggingType;

    /**
     * 物理仓库ID，关联仓库表
     */
    private Integer repositoryId;

    /**
     * 逻辑仓库ID，关联逻辑仓库表
     */
    private Integer logicRepositoryId;

    /**
     * 库位ID，关联库位表
     */
    private Integer storageLocationId;

    /**
     * 商品SKU编码，格式要求包含#符号
     */
    private String sku;

    /**
     * 操作的库存数量（正数表示增加，负数表示减少）
     */
    private Integer operatedStorageCount;
    
//    private String operatedStorageType;

    /**
     * 操作结果：1-成功，0-失败
     */
    private Integer result = 1;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createAt;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    private LocalDateTime updateAt;

    /**
     * 更新人
     */
    private String updateBy;
    private int beforeQuantity;
    private int afterQuantity;

}
