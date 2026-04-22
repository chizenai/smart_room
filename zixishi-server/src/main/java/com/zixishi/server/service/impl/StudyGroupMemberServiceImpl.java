package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyGroup;
import com.zixishi.server.entity.StudyGroupMember;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.StudyGroupMapper;
import com.zixishi.server.mapper.StudyGroupMemberMapper;
import com.zixishi.server.service.StudyGroupMemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyGroupMemberServiceImpl extends ServiceImpl<StudyGroupMemberMapper, StudyGroupMember> implements StudyGroupMemberService {

    private final StudyGroupMemberMapper studyGroupMemberMapper;
    private final StudyGroupMapper studyGroupMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean joinGroup(Long groupId, Long studentId, String message) {
        StudyGroup group = studyGroupMapper.selectById(groupId);
        if (group == null || group.getStatus() == 0) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在或已解散");
        }
        
        StudyGroupMember existingMember = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
        );
        
        if (existingMember != null) {
            if (existingMember.getIsActive() == 1) {
                throw new BusinessException("ALREADY_MEMBER", "您已经是该小组成员");
            }
            existingMember.setIsActive(1);
            existingMember.setJoinTime(LocalDateTime.now());
            existingMember.setUpdateTime(LocalDateTime.now());
            studyGroupMemberMapper.updateById(existingMember);
            
            group.setCurrentMembers(group.getCurrentMembers() + 1);
            group.setUpdateTime(LocalDateTime.now());
            studyGroupMapper.updateById(group);
            
            log.info("重新加入小组：学生ID={}, 小组ID={}", studentId, groupId);
            return true;
        }
        
        if (group.getCurrentMembers() >= group.getMaxMembers()) {
            throw new BusinessException("GROUP_FULL", "小组人数已满");
        }
        
        StudyGroupMember member = new StudyGroupMember();
        member.setGroupId(groupId);
        member.setStudentId(studentId);
        member.setRole("MEMBER");
        member.setJoinTime(LocalDateTime.now());
        member.setTotalStudyMinutes(0L);
        member.setTotalPosts(0);
        member.setIsActive(1);
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());
        
        studyGroupMemberMapper.insert(member);
        
        group.setCurrentMembers(group.getCurrentMembers() + 1);
        group.setUpdateTime(LocalDateTime.now());
        studyGroupMapper.updateById(group);
        
        log.info("加入小组：学生ID={}, 小组ID={}", studentId, groupId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean leaveGroup(Long groupId, Long studentId) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member == null) {
            throw new BusinessException("NOT_MEMBER", "您不是该小组成员");
        }
        
        if ("CREATOR".equals(member.getRole())) {
            throw new BusinessException("CREATOR_CANNOT_LEAVE", "小组创建者不能退出小组，请先解散小组");
        }
        
        member.setIsActive(0);
        member.setUpdateTime(LocalDateTime.now());
        studyGroupMemberMapper.updateById(member);
        
        StudyGroup group = studyGroupMapper.selectById(groupId);
        if (group != null) {
            group.setCurrentMembers(Math.max(0, group.getCurrentMembers() - 1));
            group.setUpdateTime(LocalDateTime.now());
            studyGroupMapper.updateById(group);
        }
        
        log.info("退出小组：学生ID={}, 小组ID={}", studentId, groupId);
        return true;
    }

    @Override
    public List<StudyGroupMember> getGroupMembers(Long groupId, Integer page, Integer size) {
        Page<StudyGroupMember> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StudyGroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyGroupMember::getGroupId, groupId)
               .eq(StudyGroupMember::getIsActive, 1)
               .orderByDesc(StudyGroupMember::getJoinTime);
        
        return studyGroupMemberMapper.selectPage(pageParam, wrapper).getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMemberRole(Long groupId, Long memberId, String newRole, Long operatorId) {
        if (!hasPermission(groupId, operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限修改成员角色");
        }
        
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, memberId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member == null) {
            throw new BusinessException("MEMBER_NOT_FOUND", "成员不存在");
        }
        
        if ("CREATOR".equals(newRole)) {
            throw new BusinessException("CANNOT_SET_CREATOR", "不能设置为创建者角色");
        }
        
        member.setRole(newRole);
        member.setUpdateTime(LocalDateTime.now());
        
        log.info("修改成员角色：小组ID={}, 成员ID={}, 新角色={}, 操作人ID={}", 
                groupId, memberId, newRole, operatorId);
        return studyGroupMemberMapper.updateById(member) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeMember(Long groupId, Long memberId, Long operatorId) {
        if (!hasPermission(groupId, operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限移除成员");
        }
        
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, memberId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member == null) {
            throw new BusinessException("MEMBER_NOT_FOUND", "成员不存在");
        }
        
        if ("CREATOR".equals(member.getRole())) {
            throw new BusinessException("CANNOT_REMOVE_CREATOR", "不能移除小组创建者");
        }
        
        member.setIsActive(0);
        member.setUpdateTime(LocalDateTime.now());
        studyGroupMemberMapper.updateById(member);
        
        StudyGroup group = studyGroupMapper.selectById(groupId);
        if (group != null) {
            group.setCurrentMembers(Math.max(0, group.getCurrentMembers() - 1));
            group.setUpdateTime(LocalDateTime.now());
            studyGroupMapper.updateById(group);
        }
        
        log.info("移除成员：小组ID={}, 成员ID={}, 操作人ID={}", groupId, memberId, operatorId);
        return true;
    }

    @Override
    public Map<String, Object> getMemberStatistics(Long studentId) {
        Long groupCount = studyGroupMemberMapper.selectCount(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        List<StudyGroupMember> members = studyGroupMemberMapper.selectList(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        Long totalStudyMinutes = 0L;
        Integer totalPosts = 0;
        for (StudyGroupMember member : members) {
            if (member.getTotalStudyMinutes() != null) {
                totalStudyMinutes += member.getTotalStudyMinutes();
            }
            if (member.getTotalPosts() != null) {
                totalPosts += member.getTotalPosts();
            }
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("groupCount", groupCount);
        stats.put("totalStudyMinutes", totalStudyMinutes);
        stats.put("totalPosts", totalPosts);
        
        return stats;
    }

    private boolean hasPermission(Long groupId, Long studentId, String... allowedRoles) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member == null) {
            return false;
        }
        
        for (String role : allowedRoles) {
            if (role.equals(member.getRole())) {
                return true;
            }
        }
        return false;
    }
}
