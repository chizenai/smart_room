package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.SeatExchangeRequest;
import java.util.List;

public interface SeatExchangeRequestService extends IService<SeatExchangeRequest> {
    
    SeatExchangeRequest createRequest(SeatExchangeRequest request, Long requesterId);
    
    List<SeatExchangeRequest> getMyRequests(Long studentId, Integer page, Integer size);
    
    List<SeatExchangeRequest> getPendingRequestsForMe(Long studentId, Integer page, Integer size);
    
    boolean acceptRequest(Long requestId, Long handlerId);
    
    boolean rejectRequest(Long requestId, Long handlerId, String remark);
    
    boolean cancelRequest(Long requestId, Long requesterId);
}
