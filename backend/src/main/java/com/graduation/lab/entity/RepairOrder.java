package com.graduation.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_order")
public class RepairOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String repairNo;
    private Long deviceId;
    private Long applicantId;
    private String faultType;
    private String faultDesc;
    private String faultImages;
    private Integer status;
    private Long handlerId;
    private String handleRemark;
    private LocalDateTime applyTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

