package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyGroup;
import java.util.List;
import java.util.Map;

public interface StudyGroupService extends IService<StudyGroup> {
    
    StudyGroup createGroup(StudyGroup group, Long creatorId);
    
    StudyGroup getGroupDetail(Long groupId);
    
    List<StudyGroup> searchGroups(String keyword, Integer page, Integer size);
    
    List<StudyGroup> getMyGroups(Long studentId);
    
    boolean updateGroup(Long groupId, StudyGroup group, Long operatorId);
    
    boolean disbandGroup(Long groupId, Long operatorId);
    
    List<Map<String, Object>> getGroupRanking(Long groupId, String type, Integer page, Integer size);
    
    Map<String, Object> getGroupStatistics(Long groupId);
}
