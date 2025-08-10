package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("pre_occupation_result")
public class PreOccupationResult {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("order_id")
    private Integer orderId;

    @TableField("order_detail_id")
    private Integer orderDetailId;

    @TableField("repository_id")
    private Integer repositoryId;

    @TableField("logic_repository_id")
    private Integer logicRepositoryId;

    @TableField("sku")
    private String sku;

    @TableField("pre_occupied_count")
    private Integer preOccupiedCount;

    @TableField("status")
    private Integer status;

    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    @TableField("create_at")
    private LocalDateTime createAt;

    @TableField("create_by")
    private String createBy;

    @TableField("update_at")
    private LocalDateTime updateAt;

    @TableField("update_by")
    private String updateBy;
}
