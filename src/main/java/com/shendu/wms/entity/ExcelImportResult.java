package com.shendu.wms.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel导入结果封装类
 * 包含导入的总体统计信息和详细的成功/失败记录
 */
@Data
public class ExcelImportResult<T> {
    // 总记录数
    private int totalCount;
    // 成功记录数
    private int successCount;
    // 失败记录数
    private int failCount;
    // 成功的数据列表
    private List<T> successData;
    // 失败的数据及原因
    private List<ErrorData<T>> errorDataList;

    @Data
    public static class ErrorData<T> {
        // 失败的数据
        private T data;
        // 行号
        private int rowNum;
        // 错误原因
        private String errorMsg;
    }
}
