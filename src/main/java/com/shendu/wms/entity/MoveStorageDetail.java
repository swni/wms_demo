package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 移位单明细实体类
 */
@Data
@TableName("move_storage_detail")
public class MoveStorageDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 关联移位单ID
     */
    private Integer moveStorageId;

    /**
     * 移出逻辑仓库ID
     */
    private Integer fromLogicRepoId;

    /**
     * 移入逻辑仓库ID
     */
    private Integer toLogicRepoId;

    /**
     * 移出库位ID
     */
    private Integer fromStorageLocationId;

    /**
     * 移入库位ID
     */
    private Integer toStorageLocationId;

    private Integer fromRepoId;

    private Integer toRepoId;

    /**
     * 商品SKU
     */
    private String sku;

    /**
     * 移位数量
     */
    private Integer moveCount;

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

}
