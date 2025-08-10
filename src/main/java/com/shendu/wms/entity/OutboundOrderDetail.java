package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 出库单明细表实体类
 */
@Data
@TableName("outbound_order_detail")
public class OutboundOrderDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 关联出库单ID
     */
    private Integer outboundOrderId;

    /**
     * 出库逻辑仓库ID
     */
//    @NotNull(message = "逻辑仓库ID不能为空")
    private Integer logicRepositoryId;

    /**
     * 关联产品ID
     */
    private Integer productId;

    /**
     * 商品SKU
     */
    @NotEmpty(message = "商品SKU不能为空")
    private String sku;

    /**
     * 需求数量
     */
    @Min(value = 0, message = "需求数量必须大于0")
    private Integer requiredCount;

    /**
     * 锁定数量
     */
    private Integer lockedCount;

    /**
     * 已配数量
     */
    private Integer providedCount;

    /**
     * 缺货数量
     */
    private Integer shortageCount;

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
