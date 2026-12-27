package com.graduation.lab.controller;

import com.graduation.lab.common.PageResult;
import com.graduation.lab.common.Result;
import com.graduation.lab.dto.ApprovalRequest;
import com.graduation.lab.dto.ReservationCreateRequest;
import com.graduation.lab.dto.ReservationVO;
import com.graduation.lab.entity.Reservation;
import com.graduation.lab.service.ReservationService;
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
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public Result<Reservation> create(Authentication authentication, @Valid @RequestBody ReservationCreateRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.ok(reservationService.create(userId, request));
    }

    @GetMapping("/my")
    public Result<PageResult<ReservationVO>> my(Authentication authentication,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") long pageNum,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.ok(reservationService.myList(userId, status, pageNum, pageSize));
    }

    @GetMapping("/pending")
    public Result<PageResult<ReservationVO>> pending(@RequestParam(defaultValue = "1") long pageNum,
                                                     @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(reservationService.pendingList(pageNum, pageSize));
    }

    @GetMapping
    public Result<PageResult<ReservationVO>> all(@RequestParam(required = false) Integer status,
                                                 @RequestParam(defaultValue = "1") long pageNum,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(reservationService.allList(status, pageNum, pageSize));
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approve(Authentication authentication, @PathVariable Long id, @RequestBody(required = false) ApprovalRequest request) {
        Long auditorId = (Long) authentication.getPrincipal();
        reservationService.approve(id, auditorId, request == null ? null : request.getRemark());
        return Result.ok();
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(Authentication authentication, @PathVariable Long id, @RequestBody(required = false) ApprovalRequest request) {
        Long auditorId = (Long) authentication.getPrincipal();
        reservationService.reject(id, auditorId, request == null ? null : request.getRemark());
        return Result.ok();
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(Authentication authentication, @PathVariable Long id, @RequestParam String reason) {
        Long userId = (Long) authentication.getPrincipal();
        reservationService.cancel(id, userId, reason);
        return Result.ok();
    }
}

