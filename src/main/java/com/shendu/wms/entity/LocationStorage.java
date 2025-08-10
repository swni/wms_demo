package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.shendu.wms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

/**
 * @author shaowei
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("location_storage")
//@ApiModel(value = "库位库存实体类")
public class LocationStorage extends BaseEntity {

    //@ApiModelProperty(value = "库存记录ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    //@ApiModelProperty(value = "所属物理仓库ID", required = true)
    @NotNull(message = "所属物理仓库ID不能为空")
    private Integer repositoryId;

    //@ApiModelProperty(value = "所属逻辑仓库ID", required = true)
    @NotNull(message = "所属逻辑仓库ID不能为空")
    private Integer logicRepositoryId;

    //@ApiModelProperty(value = "所属库位ID", required = true)
    @NotNull(message = "所属库位ID不能为空")
    private Integer storageLocationId;

    //@ApiModelProperty(value = "商品SKU", required = true)
    @NotBlank(message = "商品SKU不能为空")
    private String sku;

    //@ApiModelProperty(value = "库存数量", required = true)
    @NotNull(message = "库存数量不能为空")
    @PositiveOrZero(message = "库存数量不能为负数")
    private Integer productCount = 0;

    //@ApiModelProperty(value = "锁定库存数量", required = true)
    @NotNull(message = "锁定库存数量不能为空")
    @PositiveOrZero(message = "锁定库存数量不能为负数")
    private Integer lockedCount = 0;

    //@ApiModelProperty(value = "拣货序号")
    private Integer pickingSerial = 0;

    /**
     * 获取可用库存数量
     */
    public Integer getAvailableCount() {
        return productCount - lockedCount;
    }
}
