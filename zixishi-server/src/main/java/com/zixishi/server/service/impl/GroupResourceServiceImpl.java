package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.GroupResource;
import com.zixishi.server.entity.StudyGroupMember;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.GroupResourceMapper;
import com.zixishi.server.mapper.StudyGroupMemberMapper;
import com.zixishi.server.service.GroupResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupResourceServiceImpl extends ServiceImpl<GroupResourceMapper, GroupResource> implements GroupResourceService {

    private final GroupResourceMapper groupResourceMapper;
    private final StudyGroupMemberMapper studyGroupMemberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupResource uploadResource(GroupResource resource, Long studentId) {
        if (!isGroupMember(resource.getGroupId(), studentId)) {
            throw new BusinessException("NOT_MEMBER", "只有小组成员才能上传资源");
        }
        
        resource.setStudentId(studentId);
        resource.setDownloadCount(0);
        resource.setIsVisible(1);
        resource.setCreateTime(LocalDateTime.now());
        resource.setUpdateTime(LocalDateTime.now());
        
        groupResourceMapper.insert(resource);
        
        log.info("上传小组资源：小组ID={}, 学生ID={}, 资源名称={}", 
                resource.getGroupId(), studentId, resource.getResourceName());
        return resource;
    }

    @Override
    public List<GroupResource> getGroupResources(Long groupId, String resourceType, Integer page, Integer size) {
        Page<GroupResource> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<GroupResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupResource::getGroupId, groupId)
               .eq(GroupResource::getIsVisible, 1);
        
        if (resourceType != null && !resourceType.isEmpty()) {
            wrapper.eq(GroupResource::getResourceType, resourceType);
        }
        
        wrapper.orderByDesc(GroupResource::getCreateTime);
        
        return groupResourceMapper.selectPage(pageParam, wrapper).getRecords();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteResource(Long resourceId, Long operatorId) {
        GroupResource resource = groupResourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException("RESOURCE_NOT_FOUND", "资源不存在");
        }
        
        if (!resource.getStudentId().equals(operatorId) && 
            !hasGroupPermission(resource.getGroupId(), operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限删除该资源");
        }
        
        resource.setIsVisible(0);
        resource.setUpdateTime(LocalDateTime.now());
        
        log.info("删除小组资源：资源ID={}, 操作人ID={}", resourceId, operatorId);
        return groupResourceMapper.updateById(resource) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean downloadResource(Long resourceId) {
        GroupResource resource = groupResourceMapper.selectById(resourceId);
        if (resource == null || resource.getIsVisible() == 0) {
            throw new BusinessException("RESOURCE_NOT_FOUND", "资源不存在或已删除");
        }
        
        resource.setDownloadCount(resource.getDownloadCount() + 1);
        resource.setUpdateTime(LocalDateTime.now());
        
        return groupResourceMapper.updateById(resource) > 0;
    }

    private boolean isGroupMember(Long groupId, Long studentId) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        return member != null;
    }

    private boolean hasGroupPermission(Long groupId, Long studentId, String... allowedRoles) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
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
