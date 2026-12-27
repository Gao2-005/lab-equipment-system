package com.graduation.lab.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.lab.common.BusinessException;
import com.graduation.lab.common.PageResult;
import com.graduation.lab.dto.ReservationCreateRequest;
import com.graduation.lab.dto.ReservationVO;
import com.graduation.lab.entity.Device;
import com.graduation.lab.entity.Reservation;
import com.graduation.lab.entity.SysUser;
import com.graduation.lab.mapper.DeviceMapper;
import com.graduation.lab.mapper.ReservationMapper;
import com.graduation.lab.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ReservationMapper reservationMapper;
    private final DeviceMapper deviceMapper;
    private final SysUserMapper userMapper;

    public ReservationService(ReservationMapper reservationMapper, DeviceMapper deviceMapper, SysUserMapper userMapper) {
        this.reservationMapper = reservationMapper;
        this.deviceMapper = deviceMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public Reservation create(Long userId, ReservationCreateRequest request) {
        LocalDateTime start = parse(request.getStartTime());
        LocalDateTime end = parse(request.getEndTime());
        validateTime(start, end);

        // 锁定设备行，将同一设备的预约提交串行化，杜绝并发双写
        Long lockedId = deviceMapper.lockById(request.getDeviceId());
        if (lockedId == null) {
            throw new BusinessException("设备不存在");
        }
        Device device = deviceMapper.selectById(request.getDeviceId());
        if (device.getStatus() == null || device.getStatus() != 0) {
            throw new BusinessException("设备当前不可预约（维修中或已报废）");
        }

        // 冲突检测：待审核与已通过的预约都占用时段
        Long conflict = reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getDeviceId, request.getDeviceId())
                .in(Reservation::getStatus, 0, 1)
                .lt(Reservation::getStartTime, end)
                .gt(Reservation::getEndTime, start));
        if (conflict > 0) {
            throw new BusinessException("该时段已被预约，请选择其他时间");
        }

        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setDeviceId(request.getDeviceId());
        reservation.setStartTime(start);
        reservation.setEndTime(end);
        reservation.setPurpose(request.getPurpose());
        reservation.setStatus(0);
        reservationMapper.insert(reservation);
        return reservation;
    }

    public PageResult<ReservationVO> myList(Long userId, Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<Reservation> qw = new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(status != null, Reservation::getStatus, status)
                .orderByDesc(Reservation::getCreateTime);
        Page<Reservation> page = reservationMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return toPageResult(page);
    }

    public PageResult<ReservationVO> pendingList(long pageNum, long pageSize) {
        LambdaQueryWrapper<Reservation> qw = new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, 0)
                .orderByAsc(Reservation::getCreateTime);
        Page<Reservation> page = reservationMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return toPageResult(page);
    }

    public PageResult<ReservationVO> allList(Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<Reservation> qw = new LambdaQueryWrapper<Reservation>()
                .eq(status != null, Reservation::getStatus, status)
                .orderByDesc(Reservation::getCreateTime);
        Page<Reservation> page = reservationMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return toPageResult(page);
    }

    @Transactional
    public void approve(Long id, Long auditorId, String remark) {
        Reservation reservation = getRequired(id);
        if (reservation.getStatus() != 0) {
            throw new BusinessException("只有待审核的预约才能审批");
        }
        // 通过前复查冲突与设备状态
        Long conflict = reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getDeviceId, reservation.getDeviceId())
                .in(Reservation::getStatus, 0, 1)
                .ne(Reservation::getId, id)
                .lt(Reservation::getStartTime, reservation.getEndTime())
                .gt(Reservation::getEndTime, reservation.getStartTime()));
        if (conflict > 0) {
            throw new BusinessException("审批失败：该时段与已有预约冲突");
        }
        Device device = deviceMapper.selectById(reservation.getDeviceId());
        if (device == null || device.getStatus() == null || device.getStatus() != 0) {
            throw new BusinessException("设备当前不可用，无法审批通过");
        }

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(1);
        update.setAuditorId(auditorId);
        update.setAuditRemark(remark);
        update.setAuditTime(LocalDateTime.now());
        reservationMapper.updateById(update);
    }

    @Transactional
    public void reject(Long id, Long auditorId, String remark) {
        Reservation reservation = getRequired(id);
        if (reservation.getStatus() != 0) {
            throw new BusinessException("只有待审核的预约才能驳回");
        }
        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(2);
        update.setAuditorId(auditorId);
        update.setAuditRemark(remark);
        update.setAuditTime(LocalDateTime.now());
        reservationMapper.updateById(update);
    }

    @Transactional
    public void cancel(Long id, Long userId, String reason) {
        Reservation reservation = getRequired(id);
        if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
            throw new BusinessException("当前状态不可取消");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException("只能取消自己的预约");
        }
        if (reservation.getStartTime().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new BusinessException("预约开始前 1 小时内不可取消，请联系管理员");
        }
        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(3);
        update.setCancelReason(reason);
        update.setCancelTime(LocalDateTime.now());
        reservationMapper.updateById(update);
    }

    private Reservation getRequired(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException("预约不存在");
        }
        return reservation;
    }

    private LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text, TIME_FORMAT);
        } catch (Exception e) {
            throw new BusinessException("时间格式不正确");
        }
    }

    private void validateTime(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new BusinessException("不能预约过去的时间");
        }
        if (!isHalfHour(start) || !isHalfHour(end)) {
            throw new BusinessException("预约时间必须为半小时粒度（整点或半点）");
        }
        if (Duration.between(start, end).toHours() > 8) {
            throw new BusinessException("单次预约时长不能超过 8 小时");
        }
    }

    private boolean isHalfHour(LocalDateTime time) {
        return time.getSecond() == 0 && time.getNano() == 0
                && (time.getMinute() == 0 || time.getMinute() == 30);
    }

    private PageResult<ReservationVO> toPageResult(Page<Reservation> page) {
        List<ReservationVO> records = page.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    private ReservationVO toVO(Reservation r) {
        ReservationVO vo = new ReservationVO();
        vo.setId(r.getId());
        vo.setUserId(r.getUserId());
        vo.setDeviceId(r.getDeviceId());
        vo.setStartTime(r.getStartTime());
        vo.setEndTime(r.getEndTime());
        vo.setPurpose(r.getPurpose());
        vo.setStatus(r.getStatus());
        vo.setStatusText(statusText(r.getStatus()));
        vo.setAuditRemark(r.getAuditRemark());
        vo.setAuditorId(r.getAuditorId());
        vo.setAuditTime(r.getAuditTime());
        vo.setCancelReason(r.getCancelReason());
        vo.setCancelTime(r.getCancelTime());
        vo.setCreateTime(r.getCreateTime());

        Device device = deviceMapper.selectById(r.getDeviceId());
        if (device != null) {
            vo.setDeviceName(device.getName());
            vo.setDeviceNo(device.getDeviceNo());
        }
        SysUser user = userMapper.selectById(r.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
        }
        if (r.getAuditorId() != null) {
            SysUser auditor = userMapper.selectById(r.getAuditorId());
            if (auditor != null) {
                vo.setAuditorName(auditor.getRealName());
            }
        }
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        if (status == 0) {
            return "待审核";
        }
        if (status == 1) {
            return "已通过";
        }
        if (status == 2) {
            return "已驳回";
        }
        if (status == 3) {
            return "已取消";
        }
        if (status == 4) {
            return "已完成";
        }
        return "未知";
    }
}

