package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.PointsTransaction;
import com.zixishi.server.entity.Student;
import com.zixishi.server.enums.PointsSource;
import com.zixishi.server.enums.PointsType;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.PointsTransactionMapper;
import com.zixishi.server.mapper.StudentMapper;
import com.zixishi.server.service.PointsTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointsTransactionServiceImpl extends ServiceImpl<PointsTransactionMapper, PointsTransaction> implements PointsTransactionService {

    private final StudentMapper studentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addPoints(Long studentId, PointsSource source, Long sourceId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        int pointsToAdd = source.getPoints();
        int newBalance = currentPoints + pointsToAdd;

        PointsTransaction transaction = new PointsTransaction();
        transaction.setStudentId(studentId);
        transaction.setType(PointsType.INCOME.getCode());
        transaction.setPoints(pointsToAdd);
        transaction.setBalance(newBalance);
        transaction.setDescription(source.getDescription() + " +" + pointsToAdd + "积分");
        transaction.setSource(source.getCode());
        transaction.setSourceId(sourceId);
        transaction.setCreateTime(LocalDateTime.now());
        this.save(transaction);

        student.setStudyPoints(newBalance);
        studentMapper.updateById(student);

        log.info("积分增加：学生ID={}, 来源={}, 增加积分={}, 原积分={}, 新积分={}",
                studentId, source.getDescription(), pointsToAdd, currentPoints, newBalance);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductPoints(Long studentId, Integer points, String description, String source, Long sourceId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;
        if (currentPoints < points) {
            throw new BusinessException("INSUFFICIENT_POINTS", "积分不足");
        }

        int newBalance = currentPoints - points;

        PointsTransaction transaction = new PointsTransaction();
        transaction.setStudentId(studentId);
        transaction.setType(PointsType.EXPENDITURE.getCode());
        transaction.setPoints(points);
        transaction.setBalance(newBalance);
        transaction.setDescription(description);
        transaction.setSource(source);
        transaction.setSourceId(sourceId);
        transaction.setCreateTime(LocalDateTime.now());
        this.save(transaction);

        student.setStudyPoints(newBalance);
        studentMapper.updateById(student);

        log.info("积分扣减：学生ID={}, 来源={}, 扣减积分={}, 原积分={}, 新积分={}",
                studentId, description, points, currentPoints, newBalance);

        return true;
    }

    @Override
    public Page<PointsTransaction> getTransactionPage(Long studentId, Integer pageNum, Integer pageSize) {
        Page<PointsTransaction> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointsTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsTransaction::getStudentId, studentId)
                .orderByDesc(PointsTransaction::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<Map<String, Object>> getPointsRanking(Integer limit) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Student::getId, Student::getName, Student::getStudentNo, Student::getAvatarUrl, Student::getStudyPoints)
                .orderByDesc(Student::getStudyPoints)
                .last("LIMIT " + limit);

        List<Student> students = studentMapper.selectList(wrapper);
        List<Map<String, Object>> ranking = new ArrayList<>();

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            Map<String, Object> item = new HashMap<>();
            item.put("rank", i + 1);
            item.put("studentId", student.getId());
            item.put("name", student.getName());
            item.put("studentNo", student.getStudentNo());
            item.put("avatarUrl", student.getAvatarUrl());
            item.put("studyPoints", student.getStudyPoints() != null ? student.getStudyPoints() : 0);
            ranking.add(item);
        }

        log.info("获取积分排行榜：limit={}, 结果数量={}", limit, ranking.size());
        return ranking;
    }

    @Override
    public Map<String, Object> getPointsSummary(Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("STUDENT_NOT_FOUND", "学生不存在");
        }

        int currentPoints = student.getStudyPoints() != null ? student.getStudyPoints() : 0;

        LambdaQueryWrapper<PointsTransaction> incomeWrapper = new LambdaQueryWrapper<>();
        incomeWrapper.eq(PointsTransaction::getStudentId, studentId)
                .eq(PointsTransaction::getType, PointsType.INCOME.getCode());
        Long incomeCount = this.count(incomeWrapper);

        LambdaQueryWrapper<PointsTransaction> expenditureWrapper = new LambdaQueryWrapper<>();
        expenditureWrapper.eq(PointsTransaction::getStudentId, studentId)
                .eq(PointsTransaction::getType, PointsType.EXPENDITURE.getCode());
        Long expenditureCount = this.count(expenditureWrapper);

        Map<String, Object> summary = new HashMap<>();
        summary.put("currentPoints", currentPoints);
        summary.put("incomeCount", incomeCount);
        summary.put("expenditureCount", expenditureCount);

        return summary;
    }
}
