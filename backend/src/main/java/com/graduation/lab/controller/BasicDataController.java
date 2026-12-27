package com.graduation.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.lab.common.Result;
import com.graduation.lab.entity.Device;
import com.graduation.lab.entity.DeviceCategory;
import com.graduation.lab.entity.Lab;
import com.graduation.lab.mapper.DeviceCategoryMapper;
import com.graduation.lab.mapper.DeviceMapper;
import com.graduation.lab.mapper.LabMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BasicDataController {

    private final LabMapper labMapper;
    private final DeviceCategoryMapper categoryMapper;
    private final DeviceMapper deviceMapper;

    public BasicDataController(LabMapper labMapper, DeviceCategoryMapper categoryMapper, DeviceMapper deviceMapper) {
        this.labMapper = labMapper;
        this.categoryMapper = categoryMapper;
        this.deviceMapper = deviceMapper;
    }

    @GetMapping("/labs")
    public Result<List<Lab>> labs() {
        return Result.ok(labMapper.selectList(null));
    }

    @GetMapping("/device-categories")
    public Result<List<DeviceCategory>> categories() {
        return Result.ok(categoryMapper.selectList(null));
    }

    @GetMapping("/stats/device-overview")
    public Result<Map<String, Object>> deviceOverview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", deviceMapper.selectCount(null));
        data.put("available", deviceMapper.selectCount(new LambdaQueryWrapper<Device>().eq(Device::getStatus, 0)));
        data.put("repairing", deviceMapper.selectCount(new LambdaQueryWrapper<Device>().eq(Device::getStatus, 1)));
        data.put("scrapped", deviceMapper.selectCount(new LambdaQueryWrapper<Device>().eq(Device::getStatus, 2)));
        return Result.ok(data);
    }
}

