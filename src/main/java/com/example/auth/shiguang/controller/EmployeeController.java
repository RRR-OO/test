package com.example.auth.shiguang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.auth.shiguang.common.R;
import com.example.auth.shiguang.entity.Employee;
import com.example.auth.shiguang.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @PostMapping("/employee/login")
    public R<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        String password = DigestUtils.md5DigestAsHex(employee.getPassword().getBytes());
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getPhone, employee.getUsername());
        Employee emp = employeeService.getOne(wrapper);
        if (emp == null) {
            return R.error("用户名或密码错误");
        }
        if (!emp.getPassword().equals(password)) {
            return R.error("用户名或密码错误");
        }
        if (emp.getStatus() == 0) {
            return R.error("账号已禁用");
        }
        request.getSession().setAttribute("employee", emp.getId());
        return R.success(emp);
    }

    @PostMapping("/employee/logout")
    public R<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        return R.success("退出成功");
    }

    // 分页查询
    @GetMapping("/employee/page")
    public R<Page<Employee>> page(int page, int pageSize, String name) {
        Page<Employee> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Employee::getName, name);
        wrapper.orderByDesc(Employee::getUpdateTime);
        employeeService.page(pageInfo, wrapper);
        return R.success(pageInfo);
    }

    // 1. 按编号查账号：id 不存在时返回 data=null
    @GetMapping("/employee/{id}")
    public R<Employee> getById(@PathVariable Long id) {
        Employee emp = employeeService.getById(id);
        // 不存在不报错，data 直接为 null
        return R.success(emp);
    }

    // 2. 带可选条件的列表：name、status 可任意组合，四种组合都能查
    @GetMapping("/employees")
    public R<List<Employee>> list(@RequestParam(required = false) String name,
                                  @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Employee::getName, name);
        wrapper.eq(status != null, Employee::getStatus, status);
        wrapper.orderByDesc(Employee::getUpdateTime);
        List<Employee> list = employeeService.list(wrapper);
        return R.success(list);
    }

    // 3. 批量停用：请求体是 id 数组
    @PutMapping("/employees/disable")
    public R<String> disable(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return R.error("id 数组不能为空");
        }
        LambdaUpdateWrapper<Employee> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(Employee::getStatus, 0)
                .in(Employee::getId, ids);
        employeeService.update(wrapper);
        return R.success("批量停用成功");
    }

    // 4. 批量切换状态：请求体是 id 数组，1→0（停用），0→1（启用）
    @PutMapping("/employees/toggle")
    @Transactional(rollbackFor = Exception.class)
    public R<String> toggle(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return R.error("id 数组不能为空");
        }
        List<Employee> list = employeeService.listByIds(ids);
        if (list == null || list.isEmpty()) {
            return R.error("id 不存在");
        }
        int toDisable = 0;
        int toEnable = 0;
        for (Employee emp : list) {
            if (emp.getStatus() != null && emp.getStatus() == 1) {
                emp.setStatus(0);
                toDisable++;
            } else {
                emp.setStatus(1);
                toEnable++;
            }
        }
        employeeService.updateBatchById(list);
        return R.success("切换成功：停用 " + toDisable + " 个，启用 " + toEnable + " 个");
    }

    // 新增员工
    @PostMapping("/employee")
    public R<String> save(@RequestBody Employee employee) {
        employee.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
        employee.setStatus(1);
        employeeService.save(employee);
        return R.success("新增成功");
    }
}
