package com.graduation.lab.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final JdbcTemplate jdbcTemplate;

    public StatsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("deviceCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM device", Long.class));
        data.put("userCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_user", Long.class));
        data.put("reservationCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation", Long.class));
        data.put("pendingReservation", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reservation WHERE status = 0", Long.class));
        data.put("pendingRepair", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM repair_order WHERE status = 0", Long.class));
        data.put("usageCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM usage_record", Long.class));
        return data;
    }

    public List<Map<String, Object>> deviceUsageTop() {
        return jdbcTemplate.queryForList(
                "SELECT d.name AS deviceName, COUNT(r.id) AS count " +
                "FROM reservation r LEFT JOIN device d ON r.device_id = d.id " +
                "WHERE r.status IN (1, 4) " +
                "GROUP BY r.device_id, d.name ORDER BY count DESC LIMIT 5");
    }

    public List<Map<String, Object>> reservationTrend() {
        return jdbcTemplate.queryForList(
                "SELECT DATE_FORMAT(create_time, '%m-%d') AS day, COUNT(*) AS count " +
                "FROM reservation WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                "GROUP BY DATE_FORMAT(create_time, '%m-%d') ORDER BY MIN(create_time)");
    }

    public List<Map<String, Object>> repairSummary() {
        return jdbcTemplate.queryForList(
                "SELECT status, COUNT(*) AS count FROM repair_order GROUP BY status ORDER BY status");
    }
}

