package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.shendu.wms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


/**
 * @author shaowei
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("storage_location")
//@ApiModel(value = "库位实体类")
public class StorageLocation extends BaseEntity {

    //@ApiModelProperty(value = "库位ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    //@ApiModelProperty(value = "库位编码", required = true)
    @NotBlank(message = "库位编码不能为空")
    private String storageLocationCode;

    //@ApiModelProperty(value = "库位名称", required = true)
    @NotBlank(message = "库位名称不能为空")
    private String storageLocationName;

    //@ApiModelProperty(value = "所属物理仓库ID", required = true)
    @NotNull(message = "所属物理仓库ID不能为空")
    private Integer repositoryId;

    //@ApiModelProperty(value = "所属逻辑仓库ID", required = true)
    @NotNull(message = "所属逻辑仓库ID不能为空")
    private Integer logicRepositoryId;

    //@ApiModelProperty(value = "拣货序号")
    private Integer pickingSerial;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
