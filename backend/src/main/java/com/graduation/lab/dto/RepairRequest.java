package com.graduation.lab.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class RepairRequest {

    @NotNull(message = "请选择设备")
    private Long deviceId;

    private String faultType;

    @NotBlank(message = "请描述故障情况")
    private String faultDesc;
}

