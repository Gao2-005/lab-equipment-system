package com.graduation.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_process")
public class RepairProcess {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long repairOrderId;
    private String action;
    private Long operatorId;
    private String remark;
    private LocalDateTime createTime;
}

