package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("advisor")
public class Advisor {
    @TableId
    private String advisorId;
    private String password;
    private String advisorName;
    private Boolean gender;
    private Integer age;
    private String phoneNum;
    private String email;
    private String avatar;
    private String department;
    private String clubId;
}
