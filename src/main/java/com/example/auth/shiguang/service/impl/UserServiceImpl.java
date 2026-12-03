package com.example.auth.shiguang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.auth.shiguang.entity.User;
import com.example.auth.shiguang.mapper.UserMapper;
import com.example.auth.shiguang.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
