package com.graduation.lab.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationVO {

    private Long id;
    private Long userId;
    private String userName;
    private Long deviceId;
    private String deviceName;
    private String deviceNo;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose;
    private Integer status;
    private String statusText;
    private String auditRemark;
    private Long auditorId;
    private String auditorName;
    private LocalDateTime auditTime;
    private String cancelReason;
    private LocalDateTime cancelTime;
    private LocalDateTime createTime;
}

