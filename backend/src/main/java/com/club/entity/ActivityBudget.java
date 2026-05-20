package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("activity_budget")
public class ActivityBudget {
    @TableId
    private Integer budgetId;
    private String clubId;
    private String clubName;
    private String month;
    private BigDecimal totalBudget;
    private BigDecimal usedAmount;
    private BigDecimal remaining;
    private String expenseItem;
    private BigDecimal expenseAmount;
    private String status;
    private LocalDateTime payTime;
    private String recorder;
    private LocalDateTime recordTime;
}
