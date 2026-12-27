package com.graduation.lab.dto;

import com.graduation.lab.entity.RepairProcess;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RepairVO {

    private Long id;
    private String repairNo;
    private Long deviceId;
    private String deviceName;
    private String deviceNo;
    private Long applicantId;
    private String applicantName;
    private String faultType;
    private String faultDesc;
    private Integer status;
    private String statusText;
    private String handlerName;
    private String handleRemark;
    private LocalDateTime applyTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private List<RepairProcess> processes;
}

