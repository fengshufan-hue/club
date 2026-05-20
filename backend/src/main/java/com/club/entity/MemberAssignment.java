package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("member_assignment")
public class MemberAssignment {
    @TableId
    private String assignmentId;
    private String clubId;
    private String memberId;
    private String roleInClub;
    private LocalDateTime joinTime;
    private LocalDateTime leaveTime;

    @TableField(exist = false)
    private String clubName;
}
