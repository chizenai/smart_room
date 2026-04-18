package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.DailyCheckin;
import com.zixishi.server.entity.Student;
import com.zixishi.server.mapper.DailyCheckinMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.service.DailyCheckinService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class DailyCheckinServiceImpl extends ServiceImpl<DailyCheckinMapper, DailyCheckin> implements DailyCheckinService {

    @Resource
    private StudentMapper studentMapper;

    private static final int CHECKIN_POINTS = 5;

    @Override
    public Map<String, Object> getCheckinStatus(Long studentId) {
        Map<String, Object> result = new HashMap<>();
        
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            result.put("hasChecked", false);
            result.put("studyPoints", 0);
            result.put("streakDays", 0);
            return result;
        }

        boolean hasChecked = hasCheckedToday(studentId);
        int streakDays = calculateStreakDays(studentId);

        result.put("hasChecked", hasChecked);
        result.put("studyPoints", student.getStudyPoints() != null ? student.getStudyPoints() : 0);
        result.put("streakDays", streakDays);
        result.put("checkinPoints", CHECKIN_POINTS);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> doCheckin(Long studentId) {
        Map<String, Object> result = new HashMap<>();

        if (hasCheckedToday(studentId)) {
            result.put("success", false);
            result.put("message", "今日已签到");
            return result;
        }

        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        int newStreakDays = calculateStreakDays(studentId) + 1;

        DailyCheckin checkin = new DailyCheckin();
        checkin.setStudentId(studentId);
        checkin.setCheckinDate(LocalDate.now());
        checkin.setCheckinTime(LocalDateTime.now());
        checkin.setPointsEarned(CHECKIN_POINTS);
        checkin.setStreakDays(newStreakDays);
        checkin.setCreateTime(LocalDateTime.now());
        this.save(checkin);

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        student.setStudyPoints(currentPoints + CHECKIN_POINTS);
        studentMapper.updateById(student);

        result.put("success", true);
        result.put("message", "签到成功，获得 " + CHECKIN_POINTS + " 积分");
        result.put("pointsEarned", CHECKIN_POINTS);
        result.put("totalPoints", student.getStudyPoints());
        result.put("streakDays", newStreakDays);

        return result;
    }

    @Override
    public boolean hasCheckedToday(Long studentId) {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyCheckin::getStudentId, studentId)
                .eq(DailyCheckin::getCheckinDate, today);
        return this.count(wrapper) > 0;
    }

    private int calculateStreakDays(Long studentId) {
        LocalDate today = LocalDate.now();
        LocalDate checkDate = today.minusDays(1);
        int streak = 0;

        while (true) {
            LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DailyCheckin::getStudentId, studentId)
                    .eq(DailyCheckin::getCheckinDate, checkDate);
            if (this.count(wrapper) > 0) {
                streak++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }

        return streak;
    }
}
