package com.graduation.lab.controller;

import com.graduation.lab.common.PageResult;
import com.graduation.lab.common.Result;
import com.graduation.lab.dto.ReservationVO;
import com.graduation.lab.dto.UsageRequest;
import com.graduation.lab.entity.UsageRecord;
import com.graduation.lab.service.UsageService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping("/pending")
    public Result<List<ReservationVO>> pending() {
        return Result.ok(usageService.pendingList());
    }

    @PostMapping
    public Result<Void> register(Authentication authentication, @RequestBody UsageRequest request) {
        Long registrarId = (Long) authentication.getPrincipal();
        usageService.register(request, registrarId);
        return Result.ok();
    }

    @PostMapping("/batch-noshow")
    public Result<Void> batchNoshow(Authentication authentication, @RequestBody List<Long> reservationIds) {
        Long registrarId = (Long) authentication.getPrincipal();
        usageService.batchNoshow(reservationIds, registrarId);
        return Result.ok();
    }

    @GetMapping
    public Result<PageResult<UsageRecord>> list(@RequestParam(defaultValue = "1") long pageNum,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(usageService.list(pageNum, pageSize));
    }
}

