package com.example.auth.shiguang.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String phone;

    private String name;

    @TableField(exist = false)
    private String sex;

    @TableField(exist = false)
    private String idNumber;

    private String avatar;

    @TableField(exist = false)
    private Integer status;

    private LocalDateTime createTime;

    private String password;

    @TableField("failed_attempts")
    private Integer failedAttempts;

    private Boolean locked;
}
