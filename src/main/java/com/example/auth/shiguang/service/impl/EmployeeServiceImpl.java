package com.example.auth.shiguang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.auth.shiguang.entity.Employee;
import com.example.auth.shiguang.mapper.EmployeeMapper;
import com.example.auth.shiguang.service.EmployeeService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {
}