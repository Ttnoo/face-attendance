package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("attendance_record")
public class AttendanceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String checkInImage;
    private String checkOutImage;
    private String status;
    private LocalDateTime createTime;
}
