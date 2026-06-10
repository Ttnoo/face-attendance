package com.attendance.service;

import com.attendance.dto.AttendanceQueryDTO;
import com.attendance.dto.AttendanceVO;
import com.attendance.dto.DashboardStats;
import com.attendance.dto.FaceRecognizeResponse;
import com.attendance.entity.AttendanceRecord;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface AttendanceService {
    AttendanceRecord checkIn(FaceRecognizeResponse faceResult, String imageBase64);
    AttendanceRecord checkOut(FaceRecognizeResponse faceResult, String imageBase64);
    Page<AttendanceVO> page(AttendanceQueryDTO query);
    AttendanceRecord getTodayStatus(Long userId);
    DashboardStats getDashboardStats();
}
