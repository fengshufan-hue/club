package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_result")
public class ActivityResult {
    @TableId
    private Integer resultId;
    private Integer applicationId;
    private String resultStatus;
    private LocalDateTime finishTime;
    private String resultDescription;
}
