package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("venue_approval")
public class VenueApproval {
    @TableId
    private Integer approvalId;
    private String memberId;
    private String memberName;
    private String currentVenue;
    @TableField("`current_date`")
    private String currentDate;
    private String targetVenue;
    @TableField("`target_date`")
    private String targetDate;
    private String state;
    private String applyTime;
    private String finishTime;
    // Audit fields
    private String advisorId;
    private String advisorReviewTime;
    private String advisorComment;
    private String adminId;
    private String adminReviewTime;
    private String adminComment;
}
