package com.shendu.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库表 t_user
 */
@Data
@TableName("t_user")  // 指定对应的数据库表名
public class User {

    @TableId(type = IdType.AUTO)  // 主键自增
    private Long id;

    private String username;  // 用户名

    private String password;  // 密码

    private String email;     // 邮箱

    private Integer status;   // 状态：0-禁用，1-正常

    private LocalDateTime createTime;  // 创建时间

    private LocalDateTime updateTime;  // 更新时间
}
