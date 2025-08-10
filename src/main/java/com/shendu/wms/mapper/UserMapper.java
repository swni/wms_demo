package com.shendu.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shendu.wms.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户Mapper接口，继承BaseMapper获得基本CRUD能力
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    // 自定义查询：根据状态查询用户
    List<User> selectByStatus(Integer status);

    // 自定义查询：根据用户名模糊查询
    List<User> selectByUsernameLike(String username);
}
