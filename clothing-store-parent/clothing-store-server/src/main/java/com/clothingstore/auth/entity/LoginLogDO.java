package com.clothingstore.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("login_log")
public class LoginLogDO {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String clientType;

    private String loginType;

    private Integer isSuccess;

    private String failReason;

    private String ip;

    private String userAgent;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
