package com.shendu.wms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shendu.wms.entity.User;
import com.shendu.wms.mapper.UserMapper;
import com.shendu.wms.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Service实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public List<User> getUsersByStatus(Integer status) {
        return baseMapper.selectByStatus(status);
    }

    @Override
    public List<User> getUsersByUsernameLike(String username) {
        return baseMapper.selectByUsernameLike(username);
    }

    @Override
    public boolean saveUser(User user) {
        // 数据校验
        if (!StringUtils.hasText(user.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("密码不能为空");
        }

        // 设置时间
        if (user.getId() == null) {
            // 新增用户
            user.setCreateTime(LocalDateTime.now());
        }
        user.setUpdateTime(LocalDateTime.now());

        // 默认状态为正常
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        return saveOrUpdate(user);
    }
}
