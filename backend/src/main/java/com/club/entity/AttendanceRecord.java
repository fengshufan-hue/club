package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("attendance_record")
public class AttendanceRecord {
    @TableId
    private Integer recordId;
    private String memberId;
    private String memberName;
    private String activityName;
    private LocalDateTime attendanceTime;
    private String status;
    private String reason;
    private String remark;
    private String recorder;
}
