package com.example.auth.shiguang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.auth.shiguang.common.R;
import com.example.auth.shiguang.entity.User;
import com.example.auth.shiguang.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/user")
public class UserController {
    // 放在 private UserService 上面！
    private static final ConcurrentHashMap<String, Integer> failCountMap = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> failTimeMap = new ConcurrentHashMap<>();
    private static final int MAX_FAIL = 5;
    private static final long TIME_WINDOW = 5 * 60 * 1000L; //5分钟
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public R<User> login(@RequestBody User loginUser, HttpSession session) {
        String phone = loginUser.getPhone();
        String password = loginUser.getPassword();

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User dbUser = userService.getOne(wrapper);

        if (dbUser == null) {
            return R.error("手机号不存在");
        }
        if (Boolean.TRUE.equals(dbUser.getLocked())) {
            return R.error("账号已冻结，请联系管理员");
        }

        if (!dbUser.getPassword().equals(password)) {
            int count = dbUser.getFailedAttempts() == null ? 1 : dbUser.getFailedAttempts() + 1;
            dbUser.setFailedAttempts(count);
            if (count >= 5) {
                dbUser.setLocked(true);
                userService.updateById(dbUser);
                return R.error("密码连续输错5次，账号已冻结");
            }
            userService.updateById(dbUser);
            return R.error("密码错误，还剩" + (5 - count) + "次机会");
        }

        //登录成功，重置错误次数
        dbUser.setFailedAttempts(0);
        userService.updateById(dbUser);
        session.setAttribute("user", dbUser.getId());
        return R.success(dbUser);
    }
}
