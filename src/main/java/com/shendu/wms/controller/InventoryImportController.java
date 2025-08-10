package com.shendu.wms.controller;

import com.shendu.wms.common.Result;
import com.shendu.wms.entity.ExcelImportResult;
import com.shendu.wms.entity.ExcelInventoryImportDTO;
import com.shendu.wms.service.InventoryImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

/**
 * 库存Excel导入控制器
 */
@RestController
@RequestMapping("/api/inventory/import")
@RequiredArgsConstructor
//@Api(tags = "库存导入接口")
public class InventoryImportController {

    private final InventoryImportService inventoryImportService;

    /**
     * 导入库存数据
     */
    @PostMapping
//    @ApiOperation("通过Excel导入库存数据")
    public Result<ExcelImportResult<ExcelInventoryImportDTO>> importInventory(
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        // 从当前登录用户获取操作人信息
        // 实际项目中应根据认证方式获取用户ID和姓名
        Integer operatorId = 1; // 示例值，实际应从principal获取
        String operatorName = principal != null ? principal.getName() : "system";

        ExcelImportResult<ExcelInventoryImportDTO> result = inventoryImportService.importInventory(
                file, operatorId, operatorName);

        return Result.success(result);
    }
}
