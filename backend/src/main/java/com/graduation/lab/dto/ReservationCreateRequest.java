package com.graduation.lab.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ReservationCreateRequest {

    @NotNull(message = "请选择设备")
    private Long deviceId;

    @NotBlank(message = "请选择开始时间")
    private String startTime;

    @NotBlank(message = "请选择结束时间")
    private String endTime;

    @NotBlank(message = "请填写使用用途")
    private String purpose;
}

