package com.shendu.wms.entity;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * Excel中每行的入库数据
 */
@Data
public class InboundExcelData {
    /**
     * 物理仓库编码
     */
    @NotBlank(message = "物理仓库编码不能为空")
    private String repositoryCode;

    /**
     * 逻辑仓库编码
     */
    @NotBlank(message = "逻辑仓库编码不能为空")
    private String logicRepositoryCode;

    /**
     * 库位编码
     */
    @NotBlank(message = "库位编码不能为空")
    private String locationCode;

    /**
     * 商品SKU
     */
    @NotBlank(message = "商品SKU不能为空")
    @Pattern(regexp = ".+#.+", message = "SKU格式不正确，应为'商品编码#规格编码'")
    private String sku;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    private String productName;

    /**
     * 入库数量
     */
    @Min(value = 1, message = "入库数量必须大于0")
    private Integer quantity;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 生产日期
     */
    private String productionDate;

    /**
     * 有效期至
     */
    private String expiryDate;

    /**
     * 行号（用于错误提示）
     */
    private Integer rowNum;
}
