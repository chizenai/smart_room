package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyGroup;
import com.zixishi.server.entity.StudyGroupMember;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.StudyGroupMapper;
import com.zixishi.server.mapper.StudyGroupMemberMapper;
import com.zixishi.server.service.StudyGroupService;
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
public class StudyGroupServiceImpl extends ServiceImpl<StudyGroupMapper, StudyGroup> implements StudyGroupService {

    private final StudyGroupMapper studyGroupMapper;
    private final StudyGroupMemberMapper studyGroupMemberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyGroup createGroup(StudyGroup group, Long creatorId) {
        if (group.getGroupName() == null || group.getGroupName().trim().isEmpty()) {
            throw new BusinessException("GROUP_NAME_EMPTY", "小组名称不能为空");
        }
        
        group.setCreatorId(creatorId);
        group.setCurrentMembers(1);
        group.setTotalStudyMinutes(0L);
        group.setTotalPosts(0);
        group.setStatus(1);
        if (group.getMaxMembers() == null) {
            group.setMaxMembers(50);
        }
        if (group.getIsPublic() == null) {
            group.setIsPublic(1);
        }
        if (group.getJoinApprovalRequired() == null) {
            group.setJoinApprovalRequired(0);
        }
        group.setCreateTime(LocalDateTime.now());
        group.setUpdateTime(LocalDateTime.now());
        
        this.save(group);
        
        StudyGroupMember member = new StudyGroupMember();
        member.setGroupId(group.getId());
        member.setStudentId(creatorId);
        member.setRole("CREATOR");
        member.setJoinTime(LocalDateTime.now());
        member.setTotalStudyMinutes(0L);
        member.setTotalPosts(0);
        member.setIsActive(1);
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());
        studyGroupMemberMapper.insert(member);
        
        log.info("创建学习小组：创建者ID={}, 小组ID={}, 小组名称={}", creatorId, group.getId(), group.getGroupName());
        return group;
    }

    @Override
    public StudyGroup getGroupDetail(Long groupId) {
        StudyGroup group = this.getById(groupId);
        if (group == null || group.getStatus() == 0) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在或已解散");
        }
        return group;
    }

    @Override
    public List<StudyGroup> searchGroups(String keyword, Integer page, Integer size) {
        Page<StudyGroup> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StudyGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyGroup::getStatus, 1)
               .eq(StudyGroup::getIsPublic, 1);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(StudyGroup::getGroupName, keyword)
                   .or()
                   .like(StudyGroup::getGroupDescription, keyword);
        }
        
        wrapper.orderByDesc(StudyGroup::getCreateTime);
        return this.page(pageParam, wrapper).getRecords();
    }

    @Override
    public List<StudyGroup> getMyGroups(Long studentId) {
        List<StudyGroupMember> members = studyGroupMemberMapper.selectList(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (members.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> groupIds = new ArrayList<>();
        for (StudyGroupMember member : members) {
            groupIds.add(member.getGroupId());
        }
        
        return studyGroupMapper.selectList(
            new LambdaQueryWrapper<StudyGroup>()
                .in(StudyGroup::getId, groupIds)
                .eq(StudyGroup::getStatus, 1)
                .orderByDesc(StudyGroup::getCreateTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateGroup(Long groupId, StudyGroup group, Long operatorId) {
        StudyGroup existingGroup = this.getById(groupId);
        if (existingGroup == null || existingGroup.getStatus() == 0) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在或已解散");
        }
        
        if (!hasPermission(groupId, operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限修改小组信息");
        }
        
        if (group.getGroupName() != null) {
            existingGroup.setGroupName(group.getGroupName());
        }
        if (group.getGroupDescription() != null) {
            existingGroup.setGroupDescription(group.getGroupDescription());
        }
        if (group.getGroupAvatar() != null) {
            existingGroup.setGroupAvatar(group.getGroupAvatar());
        }
        if (group.getMaxMembers() != null) {
            existingGroup.setMaxMembers(group.getMaxMembers());
        }
        if (group.getIsPublic() != null) {
            existingGroup.setIsPublic(group.getIsPublic());
        }
        if (group.getJoinApprovalRequired() != null) {
            existingGroup.setJoinApprovalRequired(group.getJoinApprovalRequired());
        }
        if (group.getGroupTags() != null) {
            existingGroup.setGroupTags(group.getGroupTags());
        }
        existingGroup.setUpdateTime(LocalDateTime.now());
        
        log.info("更新小组信息：小组ID={}, 操作人ID={}", groupId, operatorId);
        return this.updateById(existingGroup);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disbandGroup(Long groupId, Long operatorId) {
        StudyGroup group = this.getById(groupId);
        if (group == null || group.getStatus() == 0) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在或已解散");
        }
        
        if (!group.getCreatorId().equals(operatorId)) {
            throw new BusinessException("NO_PERMISSION", "只有创建者可以解散小组");
        }
        
        group.setStatus(0);
        group.setUpdateTime(LocalDateTime.now());
        
        List<StudyGroupMember> members = studyGroupMemberMapper.selectList(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        for (StudyGroupMember member : members) {
            member.setIsActive(0);
            member.setUpdateTime(LocalDateTime.now());
            studyGroupMemberMapper.updateById(member);
        }
        
        log.info("解散学习小组：小组ID={}, 操作人ID={}", groupId, operatorId);
        return this.updateById(group);
    }

    @Override
    public List<Map<String, Object>> getGroupRanking(Long groupId, String type, Integer page, Integer size) {
        Page<StudyGroupMember> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StudyGroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyGroupMember::getGroupId, groupId)
               .eq(StudyGroupMember::getIsActive, 1);
        
        if ("study_time".equals(type)) {
            wrapper.orderByDesc(StudyGroupMember::getTotalStudyMinutes);
        } else if ("posts".equals(type)) {
            wrapper.orderByDesc(StudyGroupMember::getTotalPosts);
        } else {
            wrapper.orderByDesc(StudyGroupMember::getTotalStudyMinutes);
        }
        
        List<StudyGroupMember> members = studyGroupMemberMapper.selectPage(pageParam, wrapper).getRecords();
        
        List<Map<String, Object>> ranking = new ArrayList<>();
        int rank = (page - 1) * size + 1;
        for (StudyGroupMember member : members) {
            Map<String, Object> item = new HashMap<>();
            item.put("rank", rank++);
            item.put("studentId", member.getStudentId());
            item.put("totalStudyMinutes", member.getTotalStudyMinutes());
            item.put("totalPosts", member.getTotalPosts());
            item.put("joinTime", member.getJoinTime());
            item.put("role", member.getRole());
            ranking.add(item);
        }
        
        return ranking;
    }

    @Override
    public Map<String, Object> getGroupStatistics(Long groupId) {
        StudyGroup group = this.getById(groupId);
        if (group == null) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在");
        }
        
        Long memberCount = studyGroupMemberMapper.selectCount(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("groupId", group.getId());
        stats.put("groupName", group.getGroupName());
        stats.put("currentMembers", memberCount);
        stats.put("maxMembers", group.getMaxMembers());
        stats.put("totalStudyMinutes", group.getTotalStudyMinutes());
        stats.put("totalPosts", group.getTotalPosts());
        stats.put("isPublic", group.getIsPublic());
        stats.put("createTime", group.getCreateTime());
        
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
