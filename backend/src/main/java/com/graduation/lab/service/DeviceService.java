package com.graduation.lab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.lab.common.BusinessException;
import com.graduation.lab.common.PageResult;
import com.graduation.lab.dto.DeviceVO;
import com.graduation.lab.entity.Device;
import com.graduation.lab.entity.DeviceCategory;
import com.graduation.lab.entity.Lab;
import com.graduation.lab.mapper.DeviceCategoryMapper;
import com.graduation.lab.mapper.DeviceMapper;
import com.graduation.lab.mapper.LabMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private final DeviceMapper deviceMapper;
    private final LabMapper labMapper;
    private final DeviceCategoryMapper categoryMapper;

    public DeviceService(DeviceMapper deviceMapper, LabMapper labMapper, DeviceCategoryMapper categoryMapper) {
        this.deviceMapper = deviceMapper;
        this.labMapper = labMapper;
        this.categoryMapper = categoryMapper;
    }

    public PageResult<DeviceVO> list(String keyword, Long categoryId, Long labId, Integer status,
                                     long pageNum, long pageSize) {
        LambdaQueryWrapper<Device> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Device::getName, keyword).or().like(Device::getDeviceNo, keyword));
        }
        qw.eq(categoryId != null, Device::getCategoryId, categoryId)
                .eq(labId != null, Device::getLabId, labId)
                .eq(status != null, Device::getStatus, status)
                .orderByDesc(Device::getId);

        Page<Device> page = deviceMapper.selectPage(new Page<>(pageNum, pageSize), qw);

        Map<Long, String> labNames = labMapper.selectList(null).stream()
                .collect(Collectors.toMap(Lab::getId, Lab::getName));
        Map<Long, String> categoryNames = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(DeviceCategory::getId, DeviceCategory::getName));

        List<DeviceVO> records = page.getRecords().stream()
                .map(d -> toVO(d, labNames, categoryNames))
                .collect(Collectors.toList());
        return new PageResult<>(records, page.getTotal(), pageNum, pageSize);
    }

    public DeviceVO detail(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            return null;
        }
        Map<Long, String> labNames = labMapper.selectList(null).stream()
                .collect(Collectors.toMap(Lab::getId, Lab::getName));
        Map<Long, String> categoryNames = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(DeviceCategory::getId, DeviceCategory::getName));
        return toVO(device, labNames, categoryNames);
    }

    public Device create(Device device) {
        if (!StringUtils.hasText(device.getDeviceNo()) || !StringUtils.hasText(device.getName())) {
            throw new BusinessException("设备编号和名称不能为空");
        }
        Long count = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceNo, device.getDeviceNo()));
        if (count > 0) {
            throw new BusinessException("设备编号已存在");
        }
        device.setId(null);
        deviceMapper.insert(device);
        return device;
    }

    public Device update(Long id, Device device) {
        if (deviceMapper.selectById(id) == null) {
            throw new BusinessException("设备不存在");
        }
        Long count = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceNo, device.getDeviceNo())
                .ne(Device::getId, id));
        if (count > 0) {
            throw new BusinessException("设备编号已存在");
        }
        device.setId(id);
        deviceMapper.updateById(device);
        return deviceMapper.selectById(id);
    }

    public void delete(Long id) {
        if (deviceMapper.selectById(id) == null) {
            throw new BusinessException("设备不存在");
        }
        deviceMapper.deleteById(id);
    }

    public void changeStatus(Long id, Integer status) {
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException("非法的设备状态");
        }
        if (deviceMapper.selectById(id) == null) {
            throw new BusinessException("设备不存在");
        }
        Device update = new Device();
        update.setId(id);
        update.setStatus(status);
        deviceMapper.updateById(update);
    }

    private DeviceVO toVO(Device d, Map<Long, String> labNames, Map<Long, String> categoryNames) {
        DeviceVO vo = new DeviceVO();
        vo.setId(d.getId());
        vo.setDeviceNo(d.getDeviceNo());
        vo.setName(d.getName());
        vo.setCategoryId(d.getCategoryId());
        vo.setCategoryName(d.getCategoryId() == null ? null : categoryNames.get(d.getCategoryId()));
        vo.setLabId(d.getLabId());
        vo.setLabName(d.getLabId() == null ? null : labNames.get(d.getLabId()));
        vo.setModel(d.getModel());
        vo.setSpec(d.getSpec());
        vo.setManufacturer(d.getManufacturer());
        vo.setPurchaseDate(d.getPurchaseDate());
        vo.setPrice(d.getPrice());
        vo.setLocation(d.getLocation());
        vo.setStatus(d.getStatus());
        vo.setStatusText(statusText(d.getStatus()));
        vo.setDescription(d.getDescription());
        vo.setCreateTime(d.getCreateTime());
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        if (status == 0) {
            return "可用";
        }
        if (status == 1) {
            return "维修中";
        }
        if (status == 2) {
            return "报废";
        }
        return "未知";
    }
}

