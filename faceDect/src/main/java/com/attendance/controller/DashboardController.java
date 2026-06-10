package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.DashboardStats;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final AttendanceService attendanceService;

    @GetMapping("/stats")
    public Result<DashboardStats> stats() {
        return Result.success(attendanceService.getDashboardStats());
    }
}
