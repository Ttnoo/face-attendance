package com.attendance.service.impl;

import com.attendance.dto.AttendanceQueryDTO;
import com.attendance.dto.AttendanceVO;
import com.attendance.dto.DashboardStats;
import com.attendance.dto.FaceRecognizeResponse;
import com.attendance.entity.AttendanceRecord;
import com.attendance.entity.SysDepartment;
import com.attendance.entity.SysUser;
import com.attendance.mapper.AttendanceRecordMapper;
import com.attendance.mapper.SysDepartmentMapper;
import com.attendance.mapper.SysUserMapper;
import com.attendance.service.AttendanceService;
import com.attendance.util.FaceDetector;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opencv.core.Mat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRecordMapper recordMapper;
    private final SysUserMapper userMapper;
    private final SysDepartmentMapper departmentMapper;
    private final FaceDetector faceDetector;

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @Override
    public AttendanceRecord checkIn(FaceRecognizeResponse faceResult, String imageBase64) {
        Long userId = faceResult.getUserId();

        // 检查今天是否已签到
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        AttendanceRecord exist = recordMapper.selectOne(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getCheckInTime, todayStart, todayEnd)
        );
        if (exist != null) {
            throw new RuntimeException("今天已签到，请勿重复签到");
        }

        // 保存签到图片
        Mat faceMat = faceDetector.detectAndCrop(imageBase64);
        String imgPath = null;
        if (faceMat != null) {
            imgPath = faceDetector.saveFaceImage(faceMat, uploadPath + "/checkin");
            faceMat.release();
        }

        AttendanceRecord record = new AttendanceRecord();
        record.setUserId(userId);
        record.setCheckInTime(LocalDateTime.now());
        record.setCheckInImage(imgPath);
        record.setStatus(determineStatus(LocalDateTime.now()));
        recordMapper.insert(record);

        log.info("签到成功: userId={}, status={}", userId, record.getStatus());
        return record;
    }

    @Override
    public AttendanceRecord checkOut(FaceRecognizeResponse faceResult, String imageBase64) {
        Long userId = faceResult.getUserId();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        AttendanceRecord exist = recordMapper.selectOne(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getCheckInTime, todayStart, todayEnd)
        );
        if (exist == null) {
            throw new RuntimeException("请先签到后再签退");
        }
        if (exist.getCheckOutTime() != null) {
            throw new RuntimeException("今天已签退，请勿重复签退");
        }

        Mat faceMat = faceDetector.detectAndCrop(imageBase64);
        String imgPath = null;
        if (faceMat != null) {
            imgPath = faceDetector.saveFaceImage(faceMat, uploadPath + "/checkout");
            faceMat.release();
        }

        exist.setCheckOutTime(LocalDateTime.now());
        exist.setCheckOutImage(imgPath);
        recordMapper.updateById(exist);

        log.info("签退成功: userId={}", userId);
        return exist;
    }

    @Override
    public Page<AttendanceVO> page(AttendanceQueryDTO query) {
        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();

        if (query.getUserId() != null) {
            wrapper.eq(AttendanceRecord::getUserId, query.getUserId());
        }
        if (query.getStartDate() != null && query.getEndDate() != null) {
            wrapper.between(AttendanceRecord::getCreateTime, query.getStartDate(), query.getEndDate() + " 23:59:59");
        }
        wrapper.orderByDesc(AttendanceRecord::getCreateTime);

        Page<AttendanceRecord> page = recordMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper
        );

        // 收集所有用户ID和部门ID
        List<Long> userIds = page.getRecords().stream()
                .map(AttendanceRecord::getUserId).distinct().collect(Collectors.toList());
        Map<Long, SysUser> userMap = new HashMap<>();
        Map<Long, String> deptMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = userMapper.selectBatchIds(userIds);
            for (SysUser u : users) {
                userMap.put(u.getId(), u);
                if (u.getDepartmentId() != null) {
                    SysDepartment dept = departmentMapper.selectById(u.getDepartmentId());
                    if (dept != null) deptMap.put(u.getId(), dept.getName());
                }
            }
        }

        Page<AttendanceVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<AttendanceVO> vos = new ArrayList<>();
        for (AttendanceRecord r : page.getRecords()) {
            AttendanceVO vo = new AttendanceVO();
            vo.setId(r.getId());
            vo.setUserId(r.getUserId());
            vo.setCheckInTime(r.getCheckInTime());
            vo.setCheckOutTime(r.getCheckOutTime());
            vo.setStatus(r.getStatus());
            SysUser u = userMap.get(r.getUserId());
            if (u != null) {
                vo.setRealName(u.getRealName());
                vo.setDepartmentName(deptMap.getOrDefault(u.getId(), ""));
            }
            vos.add(vo);
        }
        voPage.setRecords(vos);
        return voPage;
    }

    @Override
    public AttendanceRecord getTodayStatus(Long userId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        return recordMapper.selectOne(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getCheckInTime, todayStart, todayEnd)
        );
    }

    @Override
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalUsers(userMapper.selectCount(null));

        // 今日签到人数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        stats.setTodayCheckIns(recordMapper.selectCount(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .between(AttendanceRecord::getCheckInTime, todayStart, todayEnd)
        ));

        stats.setTotalDepartments(departmentMapper.selectCount(null));

        if (stats.getTotalUsers() > 0) {
            stats.setCheckInRate((double) stats.getTodayCheckIns() / stats.getTotalUsers() * 100);
        }

        return stats;
    }

    private String determineStatus(LocalDateTime checkInTime) {
        LocalTime nineAM = LocalTime.of(9, 0);
        if (checkInTime.toLocalTime().isAfter(nineAM)) {
            return "LATE";
        }
        return "NORMAL";
    }
}
