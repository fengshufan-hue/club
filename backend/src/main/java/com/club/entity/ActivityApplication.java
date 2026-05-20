package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_application")
public class ActivityApplication {
    @TableId
    private Integer applicationId;
    private String memberName;
    private String clubId;
    private String activityName;
    private String title;
    private String content;
    private LocalDateTime applyTime;
}
