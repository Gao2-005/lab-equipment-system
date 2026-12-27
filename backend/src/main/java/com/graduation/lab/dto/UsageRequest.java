package com.graduation.lab.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UsageRequest {

    private Long reservationId;
    private Integer useStatus;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String remark;
}

