package com.graduation.lab.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RealtimeService {

    private final JdbcTemplate jdbcTemplate;
    private final SimulatorService simulatorService;

    public RealtimeService(JdbcTemplate jdbcTemplate, SimulatorService simulatorService) {
        this.jdbcTemplate = jdbcTemplate;
        this.simulatorService = simulatorService;
    }

    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalReservations", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation", Long.class));
        data.put("totalStudents", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_user WHERE role = 0", Long.class));
        data.put("totalDevices", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM device", Long.class));
        data.put("todayReservations", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation WHERE create_time >= CURDATE()", Long.class));
        data.put("lastMinute", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation WHERE create_time >= NOW() - INTERVAL 1 MINUTE", Long.class));
        data.put("simulating", simulatorService.isRunning());
        return data;
    }

    public List<Map<String, Object>> trend() {
        return jdbcTemplate.queryForList(
                "SELECT DATE_FORMAT(create_time, '%H:%i') AS minute, COUNT(*) AS count " +
                "FROM reservation WHERE create_time >= NOW() - INTERVAL 60 MINUTE " +
                "GROUP BY DATE_FORMAT(create_time, '%H:%i') ORDER BY minute");
    }

    public List<Map<String, Object>> deviceHot() {
        return jdbcTemplate.queryForList(
                "SELECT d.name AS deviceName, COUNT(r.id) AS count " +
                "FROM reservation r LEFT JOIN device d ON r.device_id = d.id " +
                "GROUP BY r.device_id, d.name ORDER BY count DESC LIMIT 10");
    }

    public List<Map<String, Object>> flow() {
        return jdbcTemplate.queryForList(
                "SELECT r.id, d.name AS deviceName, u.real_name AS studentName, " +
                "r.start_time AS startTime, r.status, r.create_time AS createTime " +
                "FROM reservation r " +
                "LEFT JOIN device d ON r.device_id = d.id " +
                "LEFT JOIN sys_user u ON r.user_id = u.id " +
                "ORDER BY r.id DESC LIMIT 20");
    }
}

