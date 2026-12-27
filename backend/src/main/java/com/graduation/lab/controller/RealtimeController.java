package com.graduation.lab.controller;

import com.graduation.lab.common.Result;
import com.graduation.lab.service.RealtimeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/realtime")
public class RealtimeController {

    private final RealtimeService realtimeService;

    public RealtimeController(RealtimeService realtimeService) {
        this.realtimeService = realtimeService;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(realtimeService.overview());
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend() {
        return Result.ok(realtimeService.trend());
    }

    @GetMapping("/device-hot")
    public Result<List<Map<String, Object>>> deviceHot() {
        return Result.ok(realtimeService.deviceHot());
    }

    @GetMapping("/flow")
    public Result<List<Map<String, Object>>> flow() {
        return Result.ok(realtimeService.flow());
    }
}

