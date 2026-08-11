package com.logistics.qa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.qa.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
