package com.graduation.lab.controller;

import com.graduation.lab.common.PageResult;
import com.graduation.lab.common.Result;
import com.graduation.lab.dto.RepairRequest;
import com.graduation.lab.dto.RepairVO;
import com.graduation.lab.entity.RepairOrder;
import com.graduation.lab.service.RepairService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/repairs")
public class RepairController {

    private final RepairService repairService;

    public RepairController(RepairService repairService) {
        this.repairService = repairService;
    }

    @PostMapping
    public Result<RepairOrder> create(Authentication authentication, @Valid @RequestBody RepairRequest request) {
        Long applicantId = (Long) authentication.getPrincipal();
        return Result.ok(repairService.create(request, applicantId));
    }

    @GetMapping("/my")
    public Result<PageResult<RepairVO>> my(Authentication authentication,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") long pageNum,
                                           @RequestParam(defaultValue = "10") long pageSize) {
        Long applicantId = (Long) authentication.getPrincipal();
        return Result.ok(repairService.myList(applicantId, status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<RepairVO> detail(@PathVariable Long id) {
        return Result.ok(repairService.detail(id));
    }

    @GetMapping
    public Result<PageResult<RepairVO>> all(@RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(repairService.allList(status, pageNum, pageSize));
    }

    @PutMapping("/{id}/accept")
    public Result<Void> accept(Authentication authentication, @PathVariable Long id, @RequestParam(required = false) String remark) {
        Long handlerId = (Long) authentication.getPrincipal();
        repairService.accept(id, handlerId, remark);
        return Result.ok();
    }

    @PutMapping("/{id}/finish")
    public Result<Void> finish(Authentication authentication, @PathVariable Long id, @RequestParam(required = false) String remark) {
        Long handlerId = (Long) authentication.getPrincipal();
        repairService.finish(id, handlerId, remark);
        return Result.ok();
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(Authentication authentication, @PathVariable Long id, @RequestParam(required = false) String remark) {
        Long handlerId = (Long) authentication.getPrincipal();
        repairService.reject(id, handlerId, remark);
        return Result.ok();
    }
}

