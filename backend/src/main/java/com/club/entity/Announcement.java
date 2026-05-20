package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("announcement")
public class Announcement {
    @TableId
    private Integer announcementId;
    private String title;
    private String announcementType;
    private String importance;
    private String content;
    private String author;
    private LocalDateTime releaseTime;
}
