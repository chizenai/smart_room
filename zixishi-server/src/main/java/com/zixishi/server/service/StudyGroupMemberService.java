package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyGroupMember;
import java.util.List;
import java.util.Map;

public interface StudyGroupMemberService extends IService<StudyGroupMember> {
    
    boolean joinGroup(Long groupId, Long studentId, String message);
    
    boolean leaveGroup(Long groupId, Long studentId);
    
    List<StudyGroupMember> getGroupMembers(Long groupId, Integer page, Integer size);
    
    boolean updateMemberRole(Long groupId, Long memberId, String newRole, Long operatorId);
    
    boolean removeMember(Long groupId, Long memberId, Long operatorId);
    
    Map<String, Object> getMemberStatistics(Long studentId);
}
