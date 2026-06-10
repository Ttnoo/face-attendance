package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.AttendanceRecord;
import com.attendance.service.AttendanceService;
import com.attendance.service.FaceService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final FaceService faceService;

    @PostMapping("/check-in")
    public Result<AttendanceRecord> checkIn(@RequestBody FaceRecognizeRequest request) {
        FaceRecognizeResponse faceResult = faceService.recognize(request.getImageBase64());
        if (!faceResult.isMatched()) {
            return Result.error(400, "人脸识别失败，请重试");
        }
        return Result.success(attendanceService.checkIn(faceResult, request.getImageBase64()));
    }

    @PostMapping("/check-out")
    public Result<AttendanceRecord> checkOut(@RequestBody FaceRecognizeRequest request) {
        FaceRecognizeResponse faceResult = faceService.recognize(request.getImageBase64());
        if (!faceResult.isMatched()) {
            return Result.error(400, "人脸识别失败，请重试");
        }
        return Result.success(attendanceService.checkOut(faceResult, request.getImageBase64()));
    }

    @GetMapping("/records")
    public Result<Page<AttendanceVO>> records(AttendanceQueryDTO query) {
        return Result.success(attendanceService.page(query));
    }

    @GetMapping("/today-status")
    public Result<AttendanceRecord> todayStatus(@RequestParam Long userId) {
        return Result.success(attendanceService.getTodayStatus(userId));
    }

    @GetMapping("/statistics")
    public Result<DashboardStats> statistics() {
        return Result.success(attendanceService.getDashboardStats());
    }
}
