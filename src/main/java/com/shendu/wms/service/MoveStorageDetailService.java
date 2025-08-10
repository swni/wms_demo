package com.shendu.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.MoveStorageDetail;

import java.util.List;

/**
 * 移位单明细Service接口
 */
public interface MoveStorageDetailService extends IService<MoveStorageDetail> {

    /**
     * 根据移位单ID获取明细
     */
    Result<List<MoveStorageDetail>> getDetailsByMoveStorageId(Integer moveStorageId);

    /**
     * 添加移位单明细
     */
    Result<MoveStorageDetail> addDetail(MoveStorageDetail detail);

    /**
     * 批量添加移位单明细
     */
    Result<Boolean> batchAddDetails(List<MoveStorageDetail> details);

    /**
     * 更新移位单明细
     */
    Result<MoveStorageDetail> updateDetail(MoveStorageDetail detail);

    /**
     * 删除移位单明细
     */
    Result<Boolean> deleteDetail(Integer id);
}
