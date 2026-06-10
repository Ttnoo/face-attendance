package com.attendance.dto;

import lombok.Data;

@Data
public class AttendanceQueryDTO {
    private Long userId;
    private Long departmentId;
    private String startDate;
    private String endDate;
    private Integer page = 1;
    private Integer size = 10;
}
