package com.shendu.wms.entity;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * Excel导入请求参数
 */
@Data
public class ExcelImportRequest {
    /**
     * 导入的Excel文件
     */
    private MultipartFile file;

    /**
     * 操作人ID
     */
    private Integer operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 入库单类型：1-采购入库，2-调拨入库，3-退货入库，4-其他入库
     */
    private Integer inboundType;

    /**
     * 备注信息
     */
    private String remark;
}
