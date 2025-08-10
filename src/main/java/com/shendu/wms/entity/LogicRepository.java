package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.shendu.wms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("logic_repository")
//@ApiModel(value = "逻辑仓库实体类")
public class LogicRepository extends BaseEntity {

    //@ApiModelProperty(value = "逻辑仓库ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    //@ApiModelProperty(value = "所属物理仓库ID", required = true)
    @NotNull(message = "所属物理仓库ID不能为空")
    private Integer repositoryId;

    //@ApiModelProperty(value = "逻辑仓库编码", required = true)
    @NotBlank(message = "逻辑仓库编码不能为空")
    @Size(max = 128, message = "逻辑仓库编码长度不能超过128")
    private String logicRepositoryCode;

    //@ApiModelProperty(value = "逻辑仓库名称", required = true)
    @NotBlank(message = "逻辑仓库名称不能为空")
    @Size(max = 256, message = "逻辑仓库名称长度不能超过256")
    private String logicRepositoryName;

    //@ApiModelProperty(value = "拣货顺序：1-升序，2-降序", required = true)
    @NotNull(message = "拣货顺序不能为空")
    private Integer pickingOrder = 1;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
