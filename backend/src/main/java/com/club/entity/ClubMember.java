package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("club_member")
public class ClubMember {
    @TableId
    private String memberId;
    private String password;
    private Integer age;
    private String memberName;
    private Boolean gender;
    private String phoneNum;
    private String email;
    private String avatar;
    private String clubAdminId;
    private String advisorId;
    private String clubId;
}
