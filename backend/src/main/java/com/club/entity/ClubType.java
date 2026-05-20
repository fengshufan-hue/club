package com.club.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("club_type")
public class ClubType {
    @TableId
    private Integer typeId;
    private String typeName;
    private String typeDetail;
}
