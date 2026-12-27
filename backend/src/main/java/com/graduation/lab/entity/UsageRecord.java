package com.graduation.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("usage_record")
public class UsageRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reservationId;
    private Long deviceId;
    private Long userId;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private Integer useStatus;
    private String remark;
    private Long registrarId;
    private LocalDateTime checkTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

