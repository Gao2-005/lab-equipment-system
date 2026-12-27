package com.graduation.lab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.lab.common.BusinessException;
import com.graduation.lab.common.PageResult;
import com.graduation.lab.dto.RepairRequest;
import com.graduation.lab.dto.RepairVO;
import com.graduation.lab.entity.Device;
import com.graduation.lab.entity.RepairOrder;
import com.graduation.lab.entity.RepairProcess;
import com.graduation.lab.entity.SysUser;
import com.graduation.lab.mapper.DeviceMapper;
import com.graduation.lab.mapper.RepairOrderMapper;
import com.graduation.lab.mapper.RepairProcessMapper;
import com.graduation.lab.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RepairService {

    private final RepairOrderMapper repairOrderMapper;
    private final RepairProcessMapper repairProcessMapper;
    private final DeviceMapper deviceMapper;
    private final SysUserMapper userMapper;

    public RepairService(RepairOrderMapper repairOrderMapper, RepairProcessMapper repairProcessMapper,
                         DeviceMapper deviceMapper, SysUserMapper userMapper) {
        this.repairOrderMapper = repairOrderMapper;
        this.repairProcessMapper = repairProcessMapper;
        this.deviceMapper = deviceMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public RepairOrder create(RepairRequest request, Long applicantId) {
        Device device = deviceMapper.selectById(request.getDeviceId());
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        RepairOrder order = new RepairOrder();
        order.setRepairNo("BX" + System.currentTimeMillis());
        order.setDeviceId(request.getDeviceId());
        order.setApplicantId(applicantId);
        order.setFaultType(request.getFaultType());
        order.setFaultDesc(request.getFaultDesc());
        order.setStatus(0);
        order.setApplyTime(LocalDateTime.now());
        repairOrderMapper.insert(order);
        addProcess(order.getId(), "提交报修", applicantId, request.getFaultDesc());
        return order;
    }

    public PageResult<RepairVO> myList(Long applicantId, Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<RepairOrder> qw = new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getApplicantId, applicantId)
                .eq(status != null, RepairOrder::getStatus, status)
                .orderByDesc(RepairOrder::getCreateTime);
        Page<RepairOrder> page = repairOrderMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return toPageResult(page);
    }

    public PageResult<RepairVO> allList(Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<RepairOrder> qw = new LambdaQueryWrapper<RepairOrder>()
                .eq(status != null, RepairOrder::getStatus, status)
                .orderByDesc(RepairOrder::getCreateTime);
        Page<RepairOrder> page = repairOrderMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return toPageResult(page);
    }

    public RepairVO detail(Long id) {
        RepairOrder order = repairOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("报修单不存在");
        }
        return toVO(order);
    }

    @Transactional
    public void accept(Long id, Long handlerId, String remark) {
        RepairOrder order = getRequired(id);
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待处理的报修才能受理");
        }
        RepairOrder update = new RepairOrder();
        update.setId(id);
        update.setStatus(1);
        update.setHandlerId(handlerId);
        update.setHandleRemark(remark);
        repairOrderMapper.updateById(update);
        setDeviceStatus(order.getDeviceId(), 1);
        addProcess(id, "受理并转维修", handlerId, remark);
    }

    @Transactional
    public void finish(Long id, Long handlerId, String remark) {
        RepairOrder order = getRequired(id);
        if (order.getStatus() != 1) {
            throw new BusinessException("只有维修中的报修才能完成");
        }
        RepairOrder update = new RepairOrder();
        update.setId(id);
        update.setStatus(2);
        update.setFinishTime(LocalDateTime.now());
        update.setHandleRemark(remark);
        repairOrderMapper.updateById(update);
        setDeviceStatus(order.getDeviceId(), 0);
        addProcess(id, "维修完成", handlerId, remark);
    }

    @Transactional
    public void reject(Long id, Long handlerId, String remark) {
        RepairOrder order = getRequired(id);
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待处理的报修才能驳回");
        }
        RepairOrder update = new RepairOrder();
        update.setId(id);
        update.setStatus(3);
        update.setHandlerId(handlerId);
        update.setHandleRemark(remark);
        repairOrderMapper.updateById(update);
        addProcess(id, "驳回", handlerId, remark);
    }

    private RepairOrder getRequired(Long id) {
        RepairOrder order = repairOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("报修单不存在");
        }
        return order;
    }

    private void setDeviceStatus(Long deviceId, int status) {
        Device device = new Device();
        device.setId(deviceId);
        device.setStatus(status);
        deviceMapper.updateById(device);
    }

    private void addProcess(Long repairOrderId, String action, Long operatorId, String remark) {
        RepairProcess process = new RepairProcess();
        process.setRepairOrderId(repairOrderId);
        process.setAction(action);
        process.setOperatorId(operatorId);
        process.setRemark(remark);
        process.setCreateTime(LocalDateTime.now());
        repairProcessMapper.insert(process);
    }

    private PageResult<RepairVO> toPageResult(Page<RepairOrder> page) {
        List<RepairVO> records = page.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private RepairVO toVO(RepairOrder order) {
        RepairVO vo = new RepairVO();
        vo.setId(order.getId());
        vo.setRepairNo(order.getRepairNo());
        vo.setDeviceId(order.getDeviceId());
        vo.setApplicantId(order.getApplicantId());
        vo.setFaultType(order.getFaultType());
        vo.setFaultDesc(order.getFaultDesc());
        vo.setStatus(order.getStatus());
        vo.setStatusText(statusText(order.getStatus()));
        vo.setHandleRemark(order.getHandleRemark());
        vo.setApplyTime(order.getApplyTime());
        vo.setFinishTime(order.getFinishTime());
        vo.setCreateTime(order.getCreateTime());

        Device device = deviceMapper.selectById(order.getDeviceId());
        if (device != null) {
            vo.setDeviceName(device.getName());
            vo.setDeviceNo(device.getDeviceNo());
        }
        SysUser applicant = userMapper.selectById(order.getApplicantId());
        if (applicant != null) {
            vo.setApplicantName(applicant.getRealName());
        }
        if (order.getHandlerId() != null) {
            SysUser handler = userMapper.selectById(order.getHandlerId());
            if (handler != null) {
                vo.setHandlerName(handler.getRealName());
            }
        }
        vo.setProcesses(repairProcessMapper.selectList(new LambdaQueryWrapper<RepairProcess>()
                .eq(RepairProcess::getRepairOrderId, order.getId())
                .orderByAsc(RepairProcess::getCreateTime)));
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        if (status == 0) {
            return "待处理";
        }
        if (status == 1) {
            return "维修中";
        }
        if (status == 2) {
            return "已完成";
        }
        if (status == 3) {
            return "已驳回";
        }
        return "未知";
    }
}

