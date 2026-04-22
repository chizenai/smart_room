package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.GroupResource;
import java.util.List;

public interface GroupResourceService extends IService<GroupResource> {
    
    GroupResource uploadResource(GroupResource resource, Long studentId);
    
    List<GroupResource> getGroupResources(Long groupId, String resourceType, Integer page, Integer size);
    
    boolean deleteResource(Long resourceId, Long operatorId);
    
    boolean downloadResource(Long resourceId);
}
