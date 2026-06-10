package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.FaceRecognizeRequest;
import com.attendance.dto.FaceRecognizeResponse;
import com.attendance.dto.FaceRegisterRequest;
import com.attendance.service.FaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faces")
@RequiredArgsConstructor
public class FaceController {

    private final FaceService faceService;

    @PostMapping("/register")
    public Result<?> register(@RequestBody FaceRegisterRequest request) {
        faceService.register(request.getUserId(), request.getImageBase64());
        return Result.success("人脸注册成功");
    }

    @PostMapping("/recognize")
    public Result<FaceRecognizeResponse> recognize(@RequestBody FaceRecognizeRequest request) {
        return Result.success(faceService.recognize(request.getImageBase64()));
    }

    @GetMapping("/check/{userId}")
    public Result<Boolean> hasFace(@PathVariable Long userId) {
        return Result.success(faceService.hasFace(userId));
    }

    @DeleteMapping("/{userId}")
    public Result<?> delete(@PathVariable Long userId) {
        faceService.deleteByUserId(userId);
        return Result.success();
    }
}
