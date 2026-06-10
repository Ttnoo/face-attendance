package com.attendance.dto;

import lombok.Data;

@Data
public class FaceRegisterRequest {
    private Long userId;
    private String imageBase64;
}
