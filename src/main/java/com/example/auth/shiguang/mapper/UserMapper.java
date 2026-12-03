package com.example.auth.shiguang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.auth.shiguang.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}