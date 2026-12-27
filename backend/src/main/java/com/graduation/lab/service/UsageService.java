package com.graduation.lab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.lab.common.BusinessException;
import com.graduation.lab.common.PageResult;
import com.graduation.lab.dto.ReservationVO;
import com.graduation.lab.dto.UsageRequest;
import com.graduation.lab.entity.Device;
import com.graduation.lab.entity.Reservation;
import com.graduation.lab.entity.SysUser;
import com.graduation.lab.entity.UsageRecord;
import com.graduation.lab.mapper.DeviceMapper;
import com.graduation.lab.mapper.ReservationMapper;
import com.graduation.lab.mapper.SysUserMapper;
import com.graduation.lab.mapper.UsageRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UsageService {

    private final UsageRecordMapper usageRecordMapper;
    private final ReservationMapper reservationMapper;
    private final DeviceMapper deviceMapper;
    private final SysUserMapper userMapper;

    public UsageService(UsageRecordMapper usageRecordMapper, ReservationMapper reservationMapper,
                        DeviceMapper deviceMapper, SysUserMapper userMapper) {
        this.usageRecordMapper = usageRecordMapper;
        this.reservationMapper = reservationMapper;
        this.deviceMapper = deviceMapper;
        this.userMapper = userMapper;
    }

    public List<ReservationVO> pendingList() {
        List<Reservation> reservations = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, 1)
                .lt(Reservation::getEndTime, LocalDateTime.now())
                .orderByAsc(Reservation::getEndTime));
        Set<Long> registeredIds = usageRecordMapper.selectList(null).stream()
                .map(UsageRecord::getReservationId)
                .collect(Collectors.toSet());
        return reservations.stream()
                .filter(r -> !registeredIds.contains(r.getId()))
                .map(this::toReservationVO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void register(UsageRequest request, Long registrarId) {
        Reservation reservation = reservationMapper.selectById(request.getReservationId());
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        if (reservation.getStatus() != 1) {
            throw new BusinessException("只有已通过的预约才能登记使用");
        }
        Long count = usageRecordMapper.selectCount(new LambdaQueryWrapper<UsageRecord>()
                .eq(UsageRecord::getReservationId, request.getReservationId()));
        if (count > 0) {
            throw new BusinessException("该预约已登记使用");
        }
        if (request.getUseStatus() == null || request.getUseStatus() < 1 || request.getUseStatus() > 3) {
            throw new BusinessException("非法的使用状态");
        }

        UsageRecord record = new UsageRecord();
        record.setReservationId(request.getReservationId());
        record.setDeviceId(reservation.getDeviceId());
        record.setUserId(reservation.getUserId());
        record.setActualStartTime(request.getActualStartTime());
        record.setActualEndTime(request.getActualEndTime());
        record.setUseStatus(request.getUseStatus());
        record.setRemark(request.getRemark());
        record.setRegistrarId(registrarId);
        record.setCheckTime(LocalDateTime.now());
        usageRecordMapper.insert(record);

        Reservation update = new Reservation();
        update.setId(reservation.getId());
        update.setStatus(4);
        reservationMapper.updateById(update);
    }

    @Transactional
    public void batchNoshow(List<Long> reservationIds, Long registrarId) {
        for (Long reservationId : reservationIds) {
            UsageRequest request = new UsageRequest();
            request.setReservationId(reservationId);
            request.setUseStatus(3);
            request.setRemark("批量登记失约");
            register(request, registrarId);
        }
    }

    public PageResult<UsageRecord> list(long pageNum, long pageSize) {
        Page<UsageRecord> page = usageRecordMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<UsageRecord>().orderByDesc(UsageRecord::getCheckTime));
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    private ReservationVO toReservationVO(Reservation r) {
        ReservationVO vo = new ReservationVO();
        vo.setId(r.getId());
        vo.setUserId(r.getUserId());
        vo.setDeviceId(r.getDeviceId());
        vo.setStartTime(r.getStartTime());
        vo.setEndTime(r.getEndTime());
        vo.setPurpose(r.getPurpose());
        vo.setStatus(r.getStatus());
        vo.setStatusText("已通过");
        Device device = deviceMapper.selectById(r.getDeviceId());
        if (device != null) {
            vo.setDeviceName(device.getName());
            vo.setDeviceNo(device.getDeviceNo());
        }
        SysUser user = userMapper.selectById(r.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
        }
        return vo;
    }
}

