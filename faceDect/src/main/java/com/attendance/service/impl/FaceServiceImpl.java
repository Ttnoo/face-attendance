package com.attendance.service.impl;

import com.attendance.config.ArcSoftConfig;
import com.attendance.dto.FaceRecognizeResponse;
import com.attendance.entity.SysDepartment;
import com.attendance.entity.SysUser;
import com.attendance.entity.UserFace;
import com.attendance.mapper.SysDepartmentMapper;
import com.attendance.mapper.SysUserMapper;
import com.attendance.mapper.UserFaceMapper;
import com.attendance.service.FaceService;
import com.attendance.util.FaceDetector;
import com.attendance.util.FaceRecognizer;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opencv.core.Mat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FaceServiceImpl implements FaceService {

    private final UserFaceMapper userFaceMapper;
    private final SysUserMapper userMapper;
    private final SysDepartmentMapper departmentMapper;
    private final FaceDetector faceDetector;
    private final FaceRecognizer faceRecognizer;
    private final ArcSoftConfig arcSoftConfig;

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @Override
    public void register(Long userId, String imageBase64) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Mat faceMat = faceDetector.detectAndCrop(imageBase64);
        if (faceMat == null) {
            throw new RuntimeException("未检测到人脸，请确保图片中有清晰的正面人脸");
        }

        byte[] feature = faceRecognizer.extractFeature(faceMat);

        String faceImagePath = faceDetector.saveFaceImage(faceMat, uploadPath + "/faces");
        faceMat.release();

        // 删除旧的人脸数据
        userFaceMapper.delete(new LambdaQueryWrapper<UserFace>().eq(UserFace::getUserId, userId));

        UserFace userFace = new UserFace();
        userFace.setUserId(userId);
        userFace.setFaceImagePath(faceImagePath);
        userFace.setFeatureData(feature);
        userFace.setStatus(1);
        userFaceMapper.insert(userFace);

        log.info("人脸注册成功: userId={}", userId);
    }

    @Override
    public FaceRecognizeResponse recognize(String imageBase64) {
        Mat faceMat = faceDetector.detectAndCrop(imageBase64);
        if (faceMat == null) {
            return new FaceRecognizeResponse(false, null, null, null, 0.0);
        }

        byte[] feature = faceRecognizer.extractFeature(faceMat);
        faceMat.release();

        List<UserFace> faces = userFaceMapper.selectList(
                new LambdaQueryWrapper<UserFace>().eq(UserFace::getStatus, 1)
        );

        double bestScore = 0.0;
        UserFace bestMatch = null;

        for (UserFace uf : faces) {
            double score = faceRecognizer.compare(feature, uf.getFeatureData());
            if (score > bestScore) {
                bestScore = score;
                bestMatch = uf;
            }
        }

        if (bestMatch != null && bestScore >= arcSoftConfig.getThreshold()) {
            SysUser user = userMapper.selectById(bestMatch.getUserId());
            String deptName = "";
            if (user != null && user.getDepartmentId() != null) {
                SysDepartment dept = departmentMapper.selectById(user.getDepartmentId());
                if (dept != null) deptName = dept.getName();
            }
            return new FaceRecognizeResponse(true, bestMatch.getUserId(),
                    user != null ? user.getRealName() : "",
                    deptName, bestScore);
        }

        return new FaceRecognizeResponse(false, null, null, null, bestScore);
    }

    @Override
    public void deleteByUserId(Long userId) {
        userFaceMapper.delete(new LambdaQueryWrapper<UserFace>().eq(UserFace::getUserId, userId));
    }

    @Override
    public boolean hasFace(Long userId) {
        return userFaceMapper.selectCount(
                new LambdaQueryWrapper<UserFace>().eq(UserFace::getUserId, userId)
        ) > 0;
    }
}
