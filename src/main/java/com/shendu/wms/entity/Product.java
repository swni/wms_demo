package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.shendu.wms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;


@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
//@ApiModel(value = "商品实体类")
public class Product extends BaseEntity {

    //@ApiModelProperty(value = "产品唯一标识")
    @TableId(type = IdType.AUTO)
    private Integer id;

    //@ApiModelProperty(value = "货号", required = true)
    @NotBlank(message = "货号不能为空")
    @Size(max = 128, message = "货号长度不能超过128")
    private String productCode;

    //@ApiModelProperty(value = "品名", required = true)
    @NotBlank(message = "品名不能为空")
    @Size(max = 256, message = "品名长度不能超过256")
    private String productName;

    //@ApiModelProperty(value = "规格", required = true)
    @NotBlank(message = "规格不能为空")
    @Size(max = 256, message = "规格长度不能超过256")
    private String specification;

    //@ApiModelProperty(value = "条码", required = true)
    @NotBlank(message = "条码不能为空")
    @Size(max = 128, message = "条码长度不能超过128")
    private String barcode;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;
    /**
     * 获取SKU (货号#规格)
     */
    public String getSku() {
        return productCode + "#" + specification;
    }
}
