package com.attendance.dto;

import lombok.Data;

@Data
public class DashboardStats {
    private long totalUsers;
    private long todayCheckIns;
    private long totalDepartments;
    private double checkInRate;
}
