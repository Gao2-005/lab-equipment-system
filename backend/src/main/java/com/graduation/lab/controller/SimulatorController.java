package com.graduation.lab.controller;

import com.graduation.lab.common.Result;
import com.graduation.lab.service.SimulatorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/simulator")
public class SimulatorController {

    private final SimulatorService simulatorService;

    public SimulatorController(SimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }

    @PostMapping("/seed")
    public Result<Map<String, Object>> seed(@RequestParam(defaultValue = "300") int students,
                                            @RequestParam(defaultValue = "50") int devices,
                                            @RequestParam(defaultValue = "100000") long reservations) {
        long inserted = simulatorService.seed(students, devices, reservations);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("insertedReservations", inserted);
        data.put("message", "模拟数据生成完成");
        return Result.ok(data);
    }

    @PostMapping("/start")
    public Result<Void> start(@RequestParam(defaultValue = "10") int qps) {
        simulatorService.start(qps);
        return Result.ok();
    }

    @PostMapping("/stop")
    public Result<Void> stop() {
        simulatorService.stop();
        return Result.ok();
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("running", simulatorService.isRunning());
        return Result.ok(data);
    }
}

