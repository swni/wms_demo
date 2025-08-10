package com.shendu.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shendu.wms.entity.User;

import java.util.List;

/**
 * 用户Service接口，继承IService获得更多业务方法
 */
public interface UserService extends IService<User> {

    // 自定义方法：根据状态获取用户列表
    List<User> getUsersByStatus(Integer status);

    // 自定义方法：根据用户名模糊查询
    List<User> getUsersByUsernameLike(String username);

    // 自定义方法：保存用户并进行数据校验
    boolean saveUser(User user);
}
