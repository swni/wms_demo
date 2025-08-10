package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 移位单实体类
 */
@Data
@TableName("move_storage")
public class MoveStorage {
    private static final long serialVersionUID = 1L;

    /**
     * 移位单ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 移位单号
     */
    private String moveStorageCode;

    /**
     * 操作物理仓库ID
     */
    private Integer repositoryId;

    /**
     * 状态：1-待执行，2-已完成，3-已取消
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createAt;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    private LocalDateTime updateAt;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 一对多关系：一个移位单包含多个明细
     */
    @TableField(exist = false)
    private List<MoveStorageDetail> details;
}
