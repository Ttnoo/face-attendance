package com.attendance.service;

import com.attendance.dto.FaceRecognizeResponse;

public interface FaceService {
    void register(Long userId, String imageBase64);
    FaceRecognizeResponse recognize(String imageBase64);
    void deleteByUserId(Long userId);
    boolean hasFace(Long userId);
}
