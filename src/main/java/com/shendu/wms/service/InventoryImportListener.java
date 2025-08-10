package com.shendu.wms.service;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shendu.wms.entity.ExcelImportResult;
import com.shendu.wms.entity.ExcelInventoryImportDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Validator;
import org.springframework.validation.ObjectError;

import java.util.ArrayList;
import java.util.List;

public class InventoryImportListener extends AnalysisEventListener<ExcelInventoryImportDTO> {

    // 批量处理阈值
    private static final int BATCH_COUNT = 100;

    // 验证器
    private Validator validator;

    // 导入结果
    private final ExcelImportResult<ExcelInventoryImportDTO> importResult;

    // 临时存储数据
    private List<ExcelInventoryImportDTO> tempDataList = new ArrayList<>();

    public InventoryImportListener() {
        this.importResult = new ExcelImportResult<>();
        this.importResult.setSuccessData(new ArrayList<>());
        this.importResult.setErrorDataList(new ArrayList<>());
    }

    public InventoryImportListener(Validator validator) {
        this.validator = validator;
        this.importResult = new ExcelImportResult<>();
        this.importResult.setSuccessData(new ArrayList<>());
        this.importResult.setErrorDataList(new ArrayList<>());
    }

    @Override
    public void invoke(ExcelInventoryImportDTO data, AnalysisContext context) {
        // 记录行号(Excel行号从1开始)
        data.setRowNum(context.readRowHolder().getRowIndex() + 1);
        importResult.setTotalCount(importResult.getTotalCount() + 1);

        // 数据验证
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(data, "ExcelInventoryImportDTO");
        validator.validate(data, bindingResult);

        if (bindingResult.hasErrors()) {
            // 处理验证错误
            handleValidationError(data, bindingResult);
        } else {
            // 验证通过，加入临时列表
            tempDataList.add(data);
            // 达到阈值，进行批量处理
            if (tempDataList.size() >= BATCH_COUNT) {
                processBatchData();
                tempDataList.clear();
            }
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理剩余数据
        if (!tempDataList.isEmpty()) {
            processBatchData();
            tempDataList.clear();
        }
    }

    // 处理验证错误
    private void handleValidationError(ExcelInventoryImportDTO data, BeanPropertyBindingResult bindingResult) {
        ExcelImportResult.ErrorData<ExcelInventoryImportDTO> errorData = new ExcelImportResult.ErrorData<>();
        errorData.setData(data);
        errorData.setRowNum(data.getRowNum());

        // 拼接错误信息
        StringBuilder errorMsg = new StringBuilder();
        for (ObjectError error : bindingResult.getAllErrors()) {
            errorMsg.append(error.getDefaultMessage()).append(";");
        }
        errorData.setErrorMsg(errorMsg.toString());

        importResult.getErrorDataList().add(errorData);
        importResult.setFailCount(importResult.getFailCount() + 1);
    }

    // 批量处理数据
    private void processBatchData() {
        // 这里可以添加业务逻辑处理，如数据转换、数据库操作等
        importResult.getSuccessData().addAll(tempDataList);
        importResult.setSuccessCount(importResult.getSuccessCount() + tempDataList.size());
    }

    // 获取导入结果
    public ExcelImportResult<ExcelInventoryImportDTO> getImportResult() {
        return importResult;
    }
}
