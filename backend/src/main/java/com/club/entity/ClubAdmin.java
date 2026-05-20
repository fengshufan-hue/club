package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("club_admin")
public class ClubAdmin {
    @TableId
    private String adminId;
    private String password;
    private Integer clubTypeId;
    private String clubId;
    private String adminName;
    private Boolean gender;
    private Integer age;
    private String phoneNum;
    private String email;
    private String avatar;
}
