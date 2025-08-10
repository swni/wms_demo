package com.shendu.wms.service;

import com.shendu.wms.entity.ExcelImportResult;
import com.shendu.wms.entity.ExcelInventoryImportDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 库存Excel导入服务接口
 */
public interface InventoryImportService {

    /**
     * 导入库存数据并更新三级库存
     * @param file Excel文件
     * @param operatorId 操作人ID
     * @param operatorName 操作人姓名
     * @return 导入结果
     */
    ExcelImportResult<ExcelInventoryImportDTO> importInventory(MultipartFile file,
                                                               Integer operatorId,
                                                               String operatorName);
}
