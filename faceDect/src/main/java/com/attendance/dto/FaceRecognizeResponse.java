package com.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FaceRecognizeResponse {
    private boolean matched;
    private Long userId;
    private String realName;
    private String departmentName;
    private Double similarity;
}
