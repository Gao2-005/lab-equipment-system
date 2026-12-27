package com.graduation.lab.controller;

import com.graduation.lab.common.Result;
import com.graduation.lab.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/device-usage")
    public Result<List<Map<String, Object>>> deviceUsage() {
        return Result.ok(statsService.deviceUsageTop());
    }

    @GetMapping("/reservation-trend")
    public Result<List<Map<String, Object>>> reservationTrend() {
        return Result.ok(statsService.reservationTrend());
    }

    @GetMapping("/repair-summary")
    public Result<List<Map<String, Object>>> repairSummary() {
        return Result.ok(statsService.repairSummary());
    }
}

