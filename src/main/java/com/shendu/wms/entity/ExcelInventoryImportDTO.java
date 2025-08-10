package com.shendu.wms.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Excel库存导入数据模型
 * 对应导入模板的列结构，包含完整的字段验证
 */
@Data
public class ExcelInventoryImportDTO {

    @ExcelProperty(index = 0, value = "物理仓库ID")
    @NotNull(message = "物理仓库ID不能为空")
    @ColumnWidth(15)
    private Integer repositoryId;

//    @ExcelProperty(index = 1, value = "物理仓库编码")
//    @NotBlank(message = "物理仓库编码不能为空")
//    @ColumnWidth(15)
//    private String repositoryCode;

    @ExcelProperty(index = 1, value = "逻辑仓库ID")
    @NotNull(message = "逻辑仓库ID不能为空")
    @ColumnWidth(15)
    private Integer logicRepositoryId;

//    @ExcelProperty(index = 3, value = "逻辑仓库编码")
//    @NotBlank(message = "逻辑仓库编码不能为空")
//    @ColumnWidth(15)
//    private String logicRepositoryCode;

    @ExcelProperty(index = 2, value = "库位ID")
    @NotNull(message = "库位ID不能为空")
    @ColumnWidth(15)
    private Integer storageLocationId;

//    @ExcelProperty(index = 5, value = "库位编码")
//    @NotBlank(message = "库位编码不能为空")
//    @ColumnWidth(15)
//    private String storageLocationCode;

//    @ExcelProperty(index = 6, value = "商品编码")
//    @NotBlank(message = "商品编码不能为空")
//    @ColumnWidth(20)
//    private String productCode;

    @ExcelProperty(index = 3, value = "商品SKU")
    @NotBlank(message = "商品SKU不能为空")
    @ColumnWidth(20)
    private String sku;

//    @ExcelProperty(index = 8, value = "商品名称")
//    @NotBlank(message = "商品名称不能为空")
//    @ColumnWidth(20)
//    private String productName;

    @ExcelProperty(index = 4, value = "变动数量")
    @NotNull(message = "变动数量不能为空")
    @ColumnWidth(10)
    private Integer changeCount; // 正数表示增加，负数表示减少

    @ExcelProperty(index = 5, value = "操作类型")
    @NotBlank(message = "操作类型不能为空")
    @ColumnWidth(15)
    private String operationType; //

    @ExcelProperty(index = 6, value = "备注")
    @ColumnWidth(30)
    private String remark;

    // 内部使用，记录导入行号，不对应Excel列
    private Integer rowNum;
}
