package com.shendu.wms.model;

import lombok.Builder;
import lombok.Data;

/**
 * @author shaowei
 * @date 2025/8/7 07:43
 * @Description
 */
@Data
@Builder
public class OutboundStorageResult {
    private boolean success;
    private Integer requiredCount;
    private Integer lockedCount;
}
