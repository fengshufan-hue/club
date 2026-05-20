package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("club_info")
public class ClubInfo {
    @TableId
    private String clubId;
    private Integer typeId;
    private String clubName;
    private Integer maxCapacity;
    private Integer currentCapacity;
    private LocalDateTime establishDate;
    private String description;
}
