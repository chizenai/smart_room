package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.DailyCheckin;
import com.zixishi.server.entity.Student;
import com.zixishi.server.enums.PointsSource;
import com.zixishi.server.mapper.DailyCheckinMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.service.DailyCheckinService;
import com.zixishi.server.service.PointsTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DailyCheckinServiceImpl extends ServiceImpl<DailyCheckinMapper, DailyCheckin> implements DailyCheckinService {

    private final StudentMapper studentMapper;
    private final PointsTransactionService pointsTransactionService;

    private static final int CHECKIN_POINTS = 5;
    private static final int CONTINUOUS_7_DAYS_BONUS = 50;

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

        pointsTransactionService.addPoints(studentId, PointsSource.DAILY_CHECKIN, checkin.getId());

        StringBuilder message = new StringBuilder("签到成功，获得 " + CHECKIN_POINTS + " 积分");
        int totalPointsEarned = CHECKIN_POINTS;

        if (newStreakDays > 0 && newStreakDays % 7 == 0) {
            pointsTransactionService.addPoints(studentId, PointsSource.CONTINUOUS_STUDY_7_DAYS, checkin.getId());
            message.append("，连续学习7天额外奖励 " + CONTINUOUS_7_DAYS_BONUS + " 积分");
            totalPointsEarned += CONTINUOUS_7_DAYS_BONUS;
        }

        Student updatedStudent = studentMapper.selectById(studentId);

        result.put("success", true);
        result.put("message", message.toString());
        result.put("pointsEarned", totalPointsEarned);
        result.put("totalPoints", updatedStudent.getStudyPoints());
        result.put("streakDays", newStreakDays);

        log.info("用户签到成功：学生ID={}, 获得积分={}, 连续签到天数={}",
                studentId, totalPointsEarned, newStreakDays);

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
