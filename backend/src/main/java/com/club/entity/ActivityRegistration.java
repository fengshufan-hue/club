package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_registration")
public class ActivityRegistration {
    @TableId
    private Integer registrationId;
    private String memberId;
    private String memberName;
    private String activityName;
    private String phoneNum;
    private String clubName;
    private LocalDateTime registerTime;
    private String status;
    private String clubId;
    private String reason;
    // Audit fields
    private String reviewer;
    private String reviewTime;
    private String reviewComment;
}
