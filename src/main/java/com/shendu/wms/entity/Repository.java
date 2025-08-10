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
@TableName("repository")
//@ApiModel(value = "物理仓库实体类")
public class Repository extends BaseEntity {

    //@ApiModelProperty(value = "仓库ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    //@ApiModelProperty(value = "仓库编码", required = true)
    @NotBlank(message = "仓库编码不能为空")
    private String repositoryCode;

    //@ApiModelProperty(value = "仓库名称", required = true)
    @NotBlank(message = "仓库名称不能为空")
    private String repositoryName;

    //@ApiModelProperty(value = "默认逻辑仓库ID")
    private Integer defaultLogicRepositoryId;

    //@ApiModelProperty(value = "拣货顺序：1-升序，2-降序", required = true)
    @NotNull(message = "拣货顺序不能为空")
    private Integer pickingOrder = 1;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    private Integer LockMode;
}
