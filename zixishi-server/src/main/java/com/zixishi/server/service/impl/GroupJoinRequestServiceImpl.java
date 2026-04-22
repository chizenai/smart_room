package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.GroupJoinRequest;
import com.zixishi.server.entity.StudyGroup;
import com.zixishi.server.entity.StudyGroupMember;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.GroupJoinRequestMapper;
import com.zixishi.server.mapper.StudyGroupMapper;
import com.zixishi.server.mapper.StudyGroupMemberMapper;
import com.zixishi.server.service.GroupJoinRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupJoinRequestServiceImpl extends ServiceImpl<GroupJoinRequestMapper, GroupJoinRequest> implements GroupJoinRequestService {

    private final GroupJoinRequestMapper groupJoinRequestMapper;
    private final StudyGroupMapper studyGroupMapper;
    private final StudyGroupMemberMapper studyGroupMemberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupJoinRequest createRequest(Long groupId, Long studentId, String message) {
        StudyGroup group = studyGroupMapper.selectById(groupId);
        if (group == null || group.getStatus() == 0) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在或已解散");
        }
        
        StudyGroupMember existingMember = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (existingMember != null) {
            throw new BusinessException("ALREADY_MEMBER", "您已经是该小组成员");
        }
        
        GroupJoinRequest pendingRequest = groupJoinRequestMapper.selectOne(
            new LambdaQueryWrapper<GroupJoinRequest>()
                .eq(GroupJoinRequest::getGroupId, groupId)
                .eq(GroupJoinRequest::getStudentId, studentId)
                .eq(GroupJoinRequest::getStatus, 0)
        );
        
        if (pendingRequest != null) {
            throw new BusinessException("REQUEST_PENDING", "您已有待审核的申请");
        }
        
        GroupJoinRequest request = new GroupJoinRequest();
        request.setGroupId(groupId);
        request.setStudentId(studentId);
        request.setMessage(message);
        request.setStatus(0);
        request.setCreateTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        
        groupJoinRequestMapper.insert(request);
        
        log.info("提交加入申请：学生ID={}, 小组ID={}", studentId, groupId);
        return request;
    }

    @Override
    public List<GroupJoinRequest> getPendingRequests(Long groupId) {
        return groupJoinRequestMapper.selectList(
            new LambdaQueryWrapper<GroupJoinRequest>()
                .eq(GroupJoinRequest::getGroupId, groupId)
                .eq(GroupJoinRequest::getStatus, 0)
                .orderByDesc(GroupJoinRequest::getCreateTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveRequest(Long requestId, Long handlerId, String remark) {
        GroupJoinRequest request = groupJoinRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("REQUEST_NOT_FOUND", "申请不存在");
        }
        
        if (request.getStatus() != 0) {
            throw new BusinessException("REQUEST_ALREADY_HANDLED", "申请已处理");
        }
        
        if (!hasPermission(request.getGroupId(), handlerId)) {
            throw new BusinessException("NO_PERMISSION", "无权限审核申请");
        }
        
        StudyGroup group = studyGroupMapper.selectById(request.getGroupId());
        if (group == null || group.getStatus() == 0) {
            throw new BusinessException("GROUP_NOT_FOUND", "小组不存在或已解散");
        }
        
        if (group.getCurrentMembers() >= group.getMaxMembers()) {
            throw new BusinessException("GROUP_FULL", "小组人数已满");
        }
        
        request.setStatus(1);
        request.setHandlerId(handlerId);
        request.setHandleTime(LocalDateTime.now());
        request.setHandleRemark(remark);
        request.setUpdateTime(LocalDateTime.now());
        groupJoinRequestMapper.updateById(request);
        
        StudyGroupMember member = new StudyGroupMember();
        member.setGroupId(request.getGroupId());
        member.setStudentId(request.getStudentId());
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
        
        log.info("通过加入申请：申请ID={}, 学生ID={}, 小组ID={}, 处理人ID={}", 
                requestId, request.getStudentId(), request.getGroupId(), handlerId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectRequest(Long requestId, Long handlerId, String remark) {
        GroupJoinRequest request = groupJoinRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("REQUEST_NOT_FOUND", "申请不存在");
        }
        
        if (request.getStatus() != 0) {
            throw new BusinessException("REQUEST_ALREADY_HANDLED", "申请已处理");
        }
        
        if (!hasPermission(request.getGroupId(), handlerId)) {
            throw new BusinessException("NO_PERMISSION", "无权限审核申请");
        }
        
        request.setStatus(2);
        request.setHandlerId(handlerId);
        request.setHandleTime(LocalDateTime.now());
        request.setHandleRemark(remark);
        request.setUpdateTime(LocalDateTime.now());
        
        log.info("拒绝加入申请：申请ID={}, 学生ID={}, 小组ID={}, 处理人ID={}", 
                requestId, request.getStudentId(), request.getGroupId(), handlerId);
        return groupJoinRequestMapper.updateById(request) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelRequest(Long requestId, Long studentId) {
        GroupJoinRequest request = groupJoinRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("REQUEST_NOT_FOUND", "申请不存在");
        }
        
        if (!request.getStudentId().equals(studentId)) {
            throw new BusinessException("NO_PERMISSION", "只能取消自己的申请");
        }
        
        if (request.getStatus() != 0) {
            throw new BusinessException("REQUEST_ALREADY_HANDLED", "申请已处理，无法取消");
        }
        
        request.setStatus(2);
        request.setUpdateTime(LocalDateTime.now());
        
        log.info("取消加入申请：申请ID={}, 学生ID={}", requestId, studentId);
        return groupJoinRequestMapper.updateById(request) > 0;
    }

    private boolean hasPermission(Long groupId, Long studentId) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member == null) {
            return false;
        }
        
        return "CREATOR".equals(member.getRole()) || "ADMIN".equals(member.getRole());
    }
}
