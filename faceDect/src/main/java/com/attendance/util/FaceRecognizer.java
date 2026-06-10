package com.attendance.util;

import com.attendance.config.ArcSoftConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opencv.core.Mat;
import org.springframework.stereotype.Component;

/**
 * ArcSoft 人脸识别引擎封装
 * 需要将 ArcSoft SDK 的 native 库放入 java.library.path
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FaceRecognizer {

    private final ArcSoftConfig arcSoftConfig;

    public byte[] extractFeature(Mat faceMat) {
        log.warn("ArcSoft SDK 未配置，请将 SDK 库放入 libs/ 目录并配置 app-id 和 sdk-key");
        log.warn("当前返回模拟特征数据，仅用于开发测试");

        // 返回模拟特征
        return new byte[1024];
    }

    public double compare(byte[] feature1, byte[] feature2) {
        log.warn("ArcSoft SDK 未配置，使用模拟比对");

        // 模拟比对: 始终返回不匹配
        return 0.0;
    }
}
