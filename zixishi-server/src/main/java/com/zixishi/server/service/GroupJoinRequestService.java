package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.GroupJoinRequest;
import java.util.List;

public interface GroupJoinRequestService extends IService<GroupJoinRequest> {
    
    GroupJoinRequest createRequest(Long groupId, Long studentId, String message);
    
    List<GroupJoinRequest> getPendingRequests(Long groupId);
    
    boolean approveRequest(Long requestId, Long handlerId, String remark);
    
    boolean rejectRequest(Long requestId, Long handlerId, String remark);
    
    boolean cancelRequest(Long requestId, Long studentId);
}
