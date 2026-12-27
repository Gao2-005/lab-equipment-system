package com.graduation.lab.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DeviceVO {

    private Long id;
    private String deviceNo;
    private String name;
    private Long categoryId;
    private String categoryName;
    private Long labId;
    private String labName;
    private String model;
    private String spec;
    private String manufacturer;
    private LocalDate purchaseDate;
    private BigDecimal price;
    private String location;
    private Integer status;
    private String statusText;
    private String description;
    private LocalDateTime createTime;
}

