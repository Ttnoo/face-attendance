package com.attendance.util;

import lombok.extern.slf4j.Slf4j;
import nu.pattern.OpenCV;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Component
public class FaceDetector {

    private CascadeClassifier faceDetector;

    @PostConstruct
    public void init() {
        try {
            OpenCV.loadLocally();
            faceDetector = new CascadeClassifier();
            String cascadePath = getCascadePath();
            if (!faceDetector.load(cascadePath)) {
                log.error("加载 Haar Cascade 失败: {}", cascadePath);
            } else {
                log.info("人脸检测器初始化成功");
            }
        } catch (Exception e) {
            log.error("人脸检测器初始化失败", e);
        }
    }

    private String getCascadePath() {
        String path = System.getProperty("java.library.path");
        if (path != null) {
            for (String p : path.split(";")) {
                File f = new File(p, "haarcascade_frontalface_alt.xml");
                if (f.exists()) return f.getAbsolutePath();
            }
        }
        File f = new File("haarcascade_frontalface_alt.xml");
        if (f.exists()) return f.getAbsolutePath();
        f = new File("libs/haarcascade_frontalface_alt.xml");
        if (f.exists()) return f.getAbsolutePath();
        return "haarcascade_frontalface_alt.xml";
    }

    public Mat detectAndCrop(String base64Image) {
        try {
            byte[] imageBytes = Base64.getDecoder().decode(stripPrefix(base64Image));
            Mat image = Imgcodecs.imdecode(new MatOfByte(imageBytes), Imgcodecs.IMREAD_COLOR);
            return detectAndCrop(image);
        } catch (Exception e) {
            log.error("图片解码失败", e);
            return null;
        }
    }

    public Mat detectAndCrop(Mat image) {
        if (image == null || image.empty()) return null;
        Mat gray = new Mat();
        Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);
        Imgproc.equalizeHist(gray, gray);

        MatOfRect faces = new MatOfRect();
        faceDetector.detectMultiScale(gray, faces, 1.1, 3, 0,
                new Size(100, 100), new Size(800, 800));

        Rect[] rects = faces.toArray();
        if (rects.length == 0) {
            log.warn("未检测到人脸");
            return null;
        }

        if (rects.length > 1) {
            log.warn("检测到多张人脸: {} 张，使用第一张", rects.length);
        }

        Rect face = rects[0];
        int expand = 40;
        int x = Math.max(0, face.x - expand);
        int y = Math.max(0, face.y - expand);
        int w = Math.min(image.cols() - x, face.width + expand * 2);
        int h = Math.min(image.rows() - y, face.height + expand * 2);

        Mat cropped = new Mat(image, new Rect(x, y, w, h));
        gray.release();
        return cropped;
    }

    public boolean hasFace(String base64Image) {
        Mat result = detectAndCrop(base64Image);
        if (result != null) {
            result.release();
            return true;
        }
        return false;
    }

    public String saveFaceImage(Mat faceMat, String uploadPath) {
        try {
            File dir = new File(uploadPath);
            if (!dir.exists()) dir.mkdirs();
            String filename = UUID.randomUUID() + ".jpg";
            File outFile = new File(dir, filename);
            Imgcodecs.imwrite(outFile.getAbsolutePath(), faceMat);
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            log.error("保存人脸图片失败", e);
            return null;
        }
    }

    public String matToBase64(Mat mat) {
        MatOfByte mob = new MatOfByte();
        Imgcodecs.imencode(".jpg", mat, mob);
        return Base64.getEncoder().encodeToString(mob.toArray());
    }

    private String stripPrefix(String base64) {
        if (base64.contains(",")) {
            return base64.substring(base64.indexOf(",") + 1);
        }
        return base64;
    }
}
