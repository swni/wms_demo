package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单实体类
 */
@Data
@TableName("outbound_order")
public class OutboundOrder implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 出库单号
     */
    private String outboundOrderCode;

    /**
     * 出库物理仓库ID
     */
    @NotNull(message = "实体仓库ID不能为空")
    private Integer repositoryId;

    /**
     * 状态：1-暂存，2-待审核，3-待配货，4-配货中，5-已发货，6-已取消
     */
    private Integer status;

    /**
     * 标记：1-正常，2-缺货
     */
    private Integer mark;

    /**
     * 取消原因（状态6时必填）
     */
    private String cancelReason;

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
     * 一对多关系：一个出库单包含多个明细
     * 该字段不映射到数据库表，仅用于内存中存储关联关系
     */
    @TableField(exist = false)
    private List<OutboundOrderDetail> details;
}
