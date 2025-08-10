package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.MoveStorage;
import com.shendu.wms.entity.MoveStorageDetail;
import com.shendu.wms.mapper.MoveStorageDetailMapper;
import com.shendu.wms.mapper.MoveStorageMapper;
import com.shendu.wms.service.MoveStorageDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 移位单明细Service实现类
 */
@Service
public class MoveStorageDetailServiceImpl extends ServiceImpl<MoveStorageDetailMapper, MoveStorageDetail> implements MoveStorageDetailService {

    @Autowired
    private MoveStorageDetailMapper moveStorageDetailMapper;

    @Autowired
    private MoveStorageMapper moveStorageMapper;

    @Override
    public Result<List<MoveStorageDetail>> getDetailsByMoveStorageId(Integer moveStorageId) {
        try {
            if (moveStorageId == null) {
                return Result.error("移位单ID不能为空");
            }

            // 验证移位单是否存在
            MoveStorage moveStorage = moveStorageMapper.selectById(moveStorageId);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            List<MoveStorageDetail> details = moveStorageDetailMapper.selectByMoveStorageId(moveStorageId);
            return Result.success(details);
        } catch (Exception e) {
            return Result.error("获取移位单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<MoveStorageDetail> addDetail(MoveStorageDetail detail) {
        try {
            // 验证移位单ID
            Integer moveStorageId = detail.getMoveStorageId();
            if (moveStorageId == null) {
                return Result.error("移位单ID不能为空");
            }

            // 验证移位单是否存在及状态
            MoveStorage moveStorage = moveStorageMapper.selectById(moveStorageId);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 只有待执行状态的移位单可以添加明细
            if (moveStorage.getStatus() != 1) {
                return Result.error("只有待执行状态的移位单可以添加明细");
            }

            // 验证明细必填字段
            if (detail.getFromLogicRepoId() == null || detail.getToLogicRepoId() == null) {
                return Result.error("移出/移入逻辑仓库ID不能为空");
            }
            if (detail.getFromStorageLocationId() == null || detail.getToStorageLocationId() == null) {
                return Result.error("移出/移入库位ID不能为空");
            }
            if (detail.getSku() == null || detail.getSku().trim().isEmpty()) {
                return Result.error("SKU不能为空");
            }
            if (detail.getMoveCount() == null || detail.getMoveCount() <= 0) {
                return Result.error("移位数量必须大于0");
            }

            // 设置时间和操作人
            LocalDateTime now = LocalDateTime.now();
            detail.setCreateAt(now);
            detail.setUpdateAt(now);
            detail.setCreateBy(moveStorage.getCreateBy() != null ? moveStorage.getCreateBy() : "system");
            detail.setUpdateBy(moveStorage.getUpdateBy() != null ? moveStorage.getUpdateBy() : "system");

            moveStorageDetailMapper.insert(detail);
            return Result.success(detail);
        } catch (Exception e) {
            throw new RuntimeException("添加移位单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> batchAddDetails(List<MoveStorageDetail> details) {
        try {
            if (details == null || details.isEmpty()) {
                return Result.error("明细列表不能为空");
            }

            // 验证移位单是否存在及状态
            Integer moveStorageId = details.get(0).getMoveStorageId();
            if (moveStorageId == null) {
                return Result.error("移位单ID不能为空");
            }

            MoveStorage moveStorage = moveStorageMapper.selectById(moveStorageId);
            if (moveStorage == null) {
                return Result.error("移位单不存在");
            }

            // 只有待执行状态的移位单可以添加明细
            if (moveStorage.getStatus() != 1) {
                return Result.error("只有待执行状态的移位单可以添加明细");
            }

            LocalDateTime now = LocalDateTime.now();
            String createBy = moveStorage.getCreateBy() != null ? moveStorage.getCreateBy() : "system";
            String updateBy = moveStorage.getUpdateBy() != null ? moveStorage.getUpdateBy() : "system";

            // 批量插入
            for (MoveStorageDetail detail : details) {
                // 确保所有明细属于同一个移位单
                if (!moveStorageId.equals(detail.getMoveStorageId())) {
                    return Result.error("所有明细必须属于同一个移位单");
                }

                // 验证明细必填字段
                if (detail.getFromLogicRepoId() == null || detail.getToLogicRepoId() == null) {
                    return Result.error("移出/移入逻辑仓库ID不能为空");
                }
                if (detail.getFromStorageLocationId() == null || detail.getToStorageLocationId() == null) {
                    return Result.error("移出/移入库位ID不能为空");
                }
                if (detail.getSku() == null || detail.getSku().trim().isEmpty()) {
                    return Result.error("SKU不能为空");
                }
                if (detail.getMoveCount() == null || detail.getMoveCount() <= 0) {
                    return Result.error("移位数量必须大于0");
                }

                // 设置时间和操作人
                detail.setCreateAt(now);
                detail.setUpdateAt(now);
                detail.setCreateBy(createBy);
                detail.setUpdateBy(updateBy);
            }

            // 执行批量插入
            moveStorageDetailMapper.batchInsert(details);
            return Result.success(true);
        } catch (Exception e) {
            throw new RuntimeException("批量添加移位单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<MoveStorageDetail> updateDetail(MoveStorageDetail detail) {
        try {
            if (detail.getId() == null) {
                return Result.error("明细ID不能为空");
            }

            MoveStorageDetail existing = moveStorageDetailMapper.selectById(detail.getId());
            if (existing == null) {
                return Result.error("移位单明细不存在");
            }

            // 验证移位单状态
            MoveStorage moveStorage = moveStorageMapper.selectById(existing.getMoveStorageId());
            if (moveStorage == null) {
                return Result.error("关联的移位单不存在");
            }

            // 只有待执行状态的移位单可以修改明细
            if (moveStorage.getStatus() != 1) {
                return Result.error("只有待执行状态的移位单可以修改明细");
            }

            // 保留创建信息，更新其他字段
            detail.setMoveStorageId(existing.getMoveStorageId());
            detail.setCreateAt(existing.getCreateAt());
            detail.setCreateBy(existing.getCreateBy());
            detail.setUpdateAt(LocalDateTime.now());
            detail.setUpdateBy(moveStorage.getUpdateBy() != null ? moveStorage.getUpdateBy() : "system");

            // 验证移位数量
            if (detail.getMoveCount() != null && detail.getMoveCount() <= 0) {
                return Result.error("移位数量必须大于0");
            }

            moveStorageDetailMapper.updateById(detail);
            return Result.success(moveStorageDetailMapper.selectById(detail.getId()));
        } catch (Exception e) {
            throw new RuntimeException("更新移位单明细失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result<Boolean> deleteDetail(Integer id) {
        try {
            if (id == null) {
                return Result.error("明细ID不能为空");
            }

            MoveStorageDetail detail = moveStorageDetailMapper.selectById(id);
            if (detail == null) {
                return Result.error("移位单明细不存在");
            }

            // 验证移位单状态
            MoveStorage moveStorage = moveStorageMapper.selectById(detail.getMoveStorageId());
            if (moveStorage == null) {
                return Result.error("关联的移位单不存在");
            }

            // 只有待执行状态的移位单可以删除明细
            if (moveStorage.getStatus() != 1) {
                return Result.error("只有待执行状态的移位单可以删除明细");
            }

            moveStorageDetailMapper.deleteById(id);
            return Result.success(true);
        } catch (Exception e) {
            throw new RuntimeException("删除移位单明细失败: " + e.getMessage());
        }
    }
}
