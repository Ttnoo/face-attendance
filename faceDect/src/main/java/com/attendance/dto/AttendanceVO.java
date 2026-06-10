package com.attendance.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AttendanceVO {
    private Long id;
    private Long userId;
    private String realName;
    private String departmentName;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String status;
}
